package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable record holding raw host information returned by an active network
 * discovery probe.
 *
 * <p>Captures the responding {@link IPAddress}, optional {@link MacAddress},
 * trimmed hostname, round-trip probe latency, and discovery timestamp.
 *
 * @param ipAddress IP address of the discovered host; must not be {@code null}
 * @param macAddress hardware MAC address if resolved during discovery, or {@code null} if unavailable
 * @param hostname resolved host label; trimmed and defaults to an empty string if {@code null}
 * @param responseTimeMillis probe round-trip time in milliseconds
 * @param discoveredAt timestamp when the host was observed
 */
public record DiscoveredHost(
        IPAddress ipAddress,
        MacAddress macAddress,
        String hostname,
        long responseTimeMillis,
        Instant discoveredAt
) {
    /**
     * Creates a discovered host record using the current time as its discovery timestamp.
     *
     * @param ipAddress IP address of the discovered host; must not be {@code null}
     * @param macAddress hardware MAC address if resolved, or {@code null}
     * @param hostname resolved host label; trimmed and defaults to an empty string if {@code null}
     * @param responseTimeMillis probe round-trip time in milliseconds
     */
    public DiscoveredHost(IPAddress ipAddress, MacAddress macAddress, String hostname, long responseTimeMillis) {
        this(ipAddress, macAddress, hostname, responseTimeMillis, Instant.now());
    }

    /**
     * Validates required fields and normalizes the hostname upon construction.
     *
     * @throws NullPointerException if {@code ipAddress} is {@code null}
     */
    public DiscoveredHost {
        Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        hostname = hostname != null ? hostname.trim() : "";
    }
}
