package com.sit.ipmanager.infrastructure.web;

import java.net.InetAddress;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Applies Windows Defender Firewall outbound/forward block rules for blocked domains'
 * resolved IPv4 addresses so blocked apps/websites cannot bypass DNS sinkholing via cache.
 * Requires Administrator privileges on Windows; degrades gracefully if non-admin.
 */
public final class WindowsFirewallBlocker {

    private static final String RULE_PREFIX = "NDMF_BLOCK_";

    private WindowsFirewallBlocker() {
    }

    public static String blockDomainIps(String domain) {
        if (!isWindows()) {
            return "Firewall blocking skipped (non-Windows)";
        }
        try {
            InetAddress[] addrs = InetAddress.getAllByName(domain);
            String ips = Arrays.stream(addrs)
                    .map(InetAddress::getHostAddress)
                    .filter(ip -> ip.contains("."))
                    .distinct()
                    .collect(Collectors.joining(","));
            if (ips.isEmpty()) {
                return "No IPv4 addresses resolved for " + domain;
            }
            String ruleName = RULE_PREFIX + domain;
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + ruleName));
            int code = runNetsh(List.of(
                    "netsh", "advfirewall", "firewall", "add", "rule",
                    "name=" + ruleName,
                    "dir=out",
                    "action=block",
                    "remoteip=" + ips));
            return code == 0
                    ? "Firewall blocked IPs (" + ips + ")"
                    : "Firewall rule skipped (run as Administrator to enforce IP block)";
        } catch (Exception ex) {
            return "Firewall rule skipped: " + ex.getMessage();
        }
    }

    public static void unblockDomainIps(String domain) {
        if (!isWindows()) {
            return;
        }
        try {
            runNetsh(List.of("netsh", "advfirewall", "firewall", "delete", "rule", "name=" + RULE_PREFIX + domain));
        } catch (Exception ignored) {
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
