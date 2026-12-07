package com.sit.ipmanager.infrastructure.web;

import java.net.InetAddress;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Applies multi-layer IP blocking for blocked domains and cut-off client IPs:
 * 1) Tracks blocked IPv4 addresses in memory for instant Npcap TCP RST injection.
 * 2) Installs /32 Windows Loopback blackhole routes (route add ... 127.0.0.1 if 1),
 *    which blocks ICS/Mobile Hotspot NAT-forwarded TCP/UDP/QUIC traffic.
 * 3) Installs bidirectional Windows Defender Firewall rules (dir=in and dir=out).
 * Requires Administrator privileges on Windows; degrades gracefully if non-admin.
 */
public final class WindowsFirewallBlocker {

    private static final String RULE_PREFIX = "NDMF_BLOCK_";
    private static final Set<String> BLOCKED_DOMAINS = ConcurrentHashMap.newKeySet();
    private static final Set<String> BLOCKED_IPS = ConcurrentHashMap.newKeySet();
    private static final Map<String, Set<String>> DOMAIN_TO_IPS = new ConcurrentHashMap<>();
    private static final ExecutorService ASYNC_POOL = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "ndmf-fw-blocker");
        t.setDaemon(true);
        return t;
    });

    private WindowsFirewallBlocker() {
    }

    public static boolean isIpBlocked(String ip) {
        return ip != null && BLOCKED_IPS.contains(ip);
    }

    public static boolean isDomainOrParentBlocked(String domain) {
        if (domain == null || domain.isBlank()) {
            return false;
        }
        String candidate = domain.trim().toLowerCase();
        while (!candidate.isEmpty()) {
            if (BLOCKED_DOMAINS.contains(candidate)) {
                return true;
            }
            int dot = candidate.indexOf('.');
            if (dot < 0) {
                break;
            }
            candidate = candidate.substring(dot + 1);
        }
        return false;
    }

    public static void blockDomainAsync(String domain) {
        if (domain == null || domain.isBlank() || !BLOCKED_DOMAINS.add(domain.toLowerCase())) {
            return;
        }
        ASYNC_POOL.submit(() -> blockDomainIps(domain));
    }

    public static void blockObservedIpsAsync(String domain, List<String> observedIps) {
        if (domain == null || domain.isBlank() || observedIps == null || observedIps.isEmpty()) {
            return;
        }
        String key = domain.toLowerCase();
        BLOCKED_DOMAINS.add(key);
        List<String> publicIps = observedIps.stream()
                .filter(WindowsFirewallBlocker::isPublicIpv4)
                .distinct()
                .toList();
        if (publicIps.isEmpty()) {
            return;
        }
        Set<String> domainSet = DOMAIN_TO_IPS.computeIfAbsent(key, ignored -> ConcurrentHashMap.newKeySet());
        boolean addedNew = false;
        for (String ip : publicIps) {
            if (domainSet.add(ip)) {
                addedNew = true;
            }
            BLOCKED_IPS.add(ip);
        }
        if (addedNew && isWindows()) {
            ASYNC_POOL.submit(() -> applyOsBlocks(key, publicIps));
        }
    }

    public static String blockDomainIps(String domain) {
        String key = domain.toLowerCase();
        BLOCKED_DOMAINS.add(key);
        if (!isWindows()) {
            return "Firewall blocking skipped (non-Windows)";
        }
        try {
            InetAddress[] addrs = InetAddress.getAllByName(domain);
            List<String> publicIps = Arrays.stream(addrs)
                    .map(InetAddress::getHostAddress)
                    .filter(WindowsFirewallBlocker::isPublicIpv4)
                    .distinct()
                    .toList();
            if (publicIps.isEmpty()) {
                return "No public IPv4 addresses resolved for " + domain;
            }
            Set<String> domainSet = DOMAIN_TO_IPS.computeIfAbsent(key, ignored -> ConcurrentHashMap.newKeySet());
            domainSet.addAll(publicIps);
            BLOCKED_IPS.addAll(publicIps);
            boolean ok = applyOsBlocks(key, publicIps);
            String joined = String.join(",", publicIps);
            return ok
                    ? "Blocked IPs (" + joined + ") via firewall + blackhole route"
                    : "OS rule skipped (run PowerShell as Administrator); packet RST active";
        } catch (Exception ex) {
            return "Firewall rule skipped: " + ex.getMessage();
        }
    }

    private static boolean applyOsBlocks(String domainKey, List<String> publicIps) {
        if (!isWindows() || publicIps.isEmpty()) {
            return false;
        }
        try {
            for (String ip : publicIps) {
                runQuiet(List.of("route", "delete", ip, "mask", "255.255.255.255"));
                runQuiet(List.of("route", "add", ip, "mask", "255.255.255.255", "127.0.0.1", "metric", "1", "if", "1"));
            }
            String ips = String.join(",", publicIps);
            String ruleOut = RULE_PREFIX + "OUT_" + domainKey;
            String ruleIn = RULE_PREFIX + "IN_" + domainKey;
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleOut));
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleIn));
            int c1 = runQuiet(List.of(
                    "netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleOut, "dir=out", "action=block", "profile=any", "remoteip=" + ips));
            int c2 = runQuiet(List.of(
                    "netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleIn, "dir=in", "action=block", "profile=any", "remoteip=" + ips));
            return c1 == 0 && c2 == 0;
        } catch (Exception ex) {
            return false;
        }
    }

    public static void unblockDomainIps(String domain) {
        if (domain == null || domain.isBlank()) {
            return;
        }
        String key = domain.toLowerCase();
        BLOCKED_DOMAINS.remove(key);
        Set<String> ips = DOMAIN_TO_IPS.remove(key);
        if (ips != null) {
            for (String ip : ips) {
                boolean stillUsed = DOMAIN_TO_IPS.values().stream().anyMatch(set -> set.contains(ip));
                if (!stillUsed) {
                    BLOCKED_IPS.remove(ip);
                    if (isWindows()) {
                        try {
                            runQuiet(List.of("route", "delete", ip, "mask", "255.255.255.255"));
                        } catch (Exception ignored) {
                        }
                    }
                }
            }
        }
        if (!isWindows()) {
            return;
        }
        try {
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + RULE_PREFIX + "OUT_" + key));
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + RULE_PREFIX + "IN_" + key));
        } catch (Exception ignored) {
        }
    }

    public static String blockClientIp(String clientIp) {
        BLOCKED_IPS.add(clientIp);
        if (!isWindows()) {
            return "Client cut-off skipped (non-Windows)";
        }
        try {
            String ruleIn = "NDMF_CUTOFF_IN_" + clientIp;
            String ruleOut = "NDMF_CUTOFF_OUT_" + clientIp;
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleIn));
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleOut));
            int c1 = runQuiet(List.of("netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleIn, "dir=in", "action=block", "profile=any", "remoteip=" + clientIp));
            int c2 = runQuiet(List.of("netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleOut, "dir=out", "action=block", "profile=any", "remoteip=" + clientIp));
            return (c1 == 0 && c2 == 0)
                    ? "Device " + clientIp + " cut off via Windows Firewall + RST."
                    : "Cut-off failed (run PowerShell as Administrator).";
        } catch (Exception ex) {
            return "Cut-off failed: " + ex.getMessage();
        }
    }

    public static String unblockClientIp(String clientIp) {
        BLOCKED_IPS.remove(clientIp);
        if (!isWindows()) {
            return "Restore skipped (non-Windows)";
        }
        try {
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=NDMF_CUTOFF_IN_" + clientIp));
            runQuiet(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=NDMF_CUTOFF_OUT_" + clientIp));
            return "Restored internet access for " + clientIp + ".";
        } catch (Exception ex) {
            return "Restore failed: " + ex.getMessage();
        }
    }

    private static boolean isPublicIpv4(String ip) {
        return ip != null
                && ip.contains(".")
                && !ip.startsWith("127.")
                && !ip.startsWith("0.")
                && !ip.startsWith("192.168.137.")
                && !ip.startsWith("169.254.");
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static int runQuiet(List<String> cmd) throws Exception {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        p.waitFor(Duration.ofSeconds(3).toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);
        return p.exitValue();
    }
}
