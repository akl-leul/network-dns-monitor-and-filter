package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Represents raw host information returned by an active network discovery probe. */
public record DiscoveredHost(
        IPAddress ipAddress,
        MacAddress macAddress,
        String hostname,
        long responseTimeMillis,
        Instant discoveredAt
) {
    public DiscoveredHost(IPAddress ipAddress, MacAddress macAddress, String hostname, long responseTimeMillis) {
        this(ipAddress, macAddress, hostname, responseTimeMillis, Instant.now());
    }

    public DiscoveredHost {
        Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        hostname = hostname != null ? hostname.trim() : "";
    }
}
