package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.IPAddress;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Builds OS-specific command-line invocations for ping probes and ARP table inspection.
 */
public final class OsCommands {

    private OsCommands() {
    }

    public static boolean isWindows() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("win");
    }

    public static List<String> pingCommand(IPAddress targetIp, int timeoutMillis) {
        Objects.requireNonNull(targetIp, "targetIp must not be null");
        int boundedTimeout = Math.max(100, timeoutMillis);
        if (isWindows()) {
            return List.of("ping", "-n", "1", "-w", Integer.toString(boundedTimeout), targetIp.toString());
        }
        int seconds = Math.max(1, (int) Math.ceil(boundedTimeout / 1000.0));
        return List.of("ping", "-c", "1", "-W", Integer.toString(seconds), targetIp.toString());
    }

    public static List<String> arpTableCommand() {
        return List.of("arp", "-a");
    }
}
