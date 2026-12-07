package com.sit.ipmanager.infrastructure.web;

import java.net.InetAddress;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Applies Windows Defender Firewall block rules (both inbound and outbound, all profiles)
 * for blocked domains' resolved IPv4 addresses and individual cut-off client IPs.
 * Requires Administrator privileges on Windows; degrades gracefully if non-admin.
 */
public final class WindowsFirewallBlocker {

    private static final String RULE_PREFIX = "NDMF_BLOCK_";
    private static final Set<String> BLOCKED_DOMAINS = ConcurrentHashMap.newKeySet();
    private static final ExecutorService ASYNC_POOL = Executors.newCachedThreadPool(r -> {
        Thread t = new Thread(r, "ndmf-fw-blocker");
        t.setDaemon(true);
        return t;
    });

    private WindowsFirewallBlocker() {
    }

    public static void blockDomainAsync(String domain) {
        if (domain == null || domain.isBlank() || !BLOCKED_DOMAINS.add(domain.toLowerCase())) {
            return;
        }
        ASYNC_POOL.submit(() -> blockDomainIps(domain));
    }

    public static String blockDomainIps(String domain) {
        if (!isWindows()) {
            return "Firewall blocking skipped (non-Windows)";
        }
        BLOCKED_DOMAINS.add(domain.toLowerCase());
        try {
            InetAddress[] addrs = InetAddress.getAllByName(domain);
            String ips = Arrays.stream(addrs)
                    .map(InetAddress::getHostAddress)
                    .filter(ip -> ip.contains(".") && !ip.startsWith("127.") && !ip.startsWith("192.168.137."))
                    .distinct()
                    .collect(Collectors.joining(","));
            if (ips.isEmpty()) {
                return "No public IPv4 addresses resolved for " + domain;
            }
            String ruleOut = RULE_PREFIX + "OUT_" + domain;
            String ruleIn = RULE_PREFIX + "IN_" + domain;
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleOut));
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleIn));
            int c1 = runNetsh(List.of(
                    "netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleOut, "dir=out", "action=block", "profile=any", "remoteip=" + ips));
            int c2 = runNetsh(List.of(
                    "netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleIn, "dir=in", "action=block", "profile=any", "remoteip=" + ips));
            return (c1 == 0 && c2 == 0)
                    ? "Firewall blocked IPs (" + ips + ")"
                    : "Firewall rule skipped (run PowerShell as Administrator)";
        } catch (Exception ex) {
            return "Firewall rule skipped: " + ex.getMessage();
        }
    }

    public static void unblockDomainIps(String domain) {
        if (!isWindows()) {
            return;
        }
        BLOCKED_DOMAINS.remove(domain.toLowerCase());
        try {
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + RULE_PREFIX + "OUT_" + domain));
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + RULE_PREFIX + "IN_" + domain));
        } catch (Exception ignored) {
        }
    }

    public static String blockClientIp(String clientIp) {
        if (!isWindows()) {
            return "Client cut-off skipped (non-Windows)";
        }
        try {
            String ruleIn = "NDMF_CUTOFF_IN_" + clientIp;
            String ruleOut = "NDMF_CUTOFF_OUT_" + clientIp;
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleIn));
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleOut));
            int c1 = runNetsh(List.of("netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleIn, "dir=in", "action=block", "profile=any", "remoteip=" + clientIp));
            int c2 = runNetsh(List.of("netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleOut, "dir=out", "action=block", "profile=any", "remoteip=" + clientIp));
            return (c1 == 0 && c2 == 0)
                    ? "Device " + clientIp + " cut off via Windows Firewall."
                    : "Cut-off failed (run PowerShell as Administrator).";
        } catch (Exception ex) {
            return "Cut-off failed: " + ex.getMessage();
        }
    }

    public static String unblockClientIp(String clientIp) {
        if (!isWindows()) {
            return "Restore skipped (non-Windows)";
        }
        try {
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=NDMF_CUTOFF_IN_" + clientIp));
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=NDMF_CUTOFF_OUT_" + clientIp));
            return "Restored internet access for " + clientIp + ".";
        } catch (Exception ex) {
            return "Restore failed: " + ex.getMessage();
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static int runNetsh(List<String> cmd) throws Exception {
        Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
        p.waitFor(Duration.ofSeconds(3).toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);
        return p.exitValue();
    }
}
