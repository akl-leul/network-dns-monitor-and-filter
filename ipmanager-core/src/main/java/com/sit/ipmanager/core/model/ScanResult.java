package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Represents a single host observation recorded during a network scan. */
public record ScanResult(
        String id,
        String scanId,
        IPAddress ipAddress,
        MacAddress macAddress,
        String hostname,
        String vendor,
        boolean reachable,
        Instant observedAt
) {
    public ScanResult {
        id = Objects.requireNonNull(id, "id must not be null");
        scanId = Objects.requireNonNull(scanId, "scanId must not be null");
        ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        hostname = hostname != null ? hostname.trim() : "";
        vendor = vendor != null ? vendor.trim() : "";
        observedAt = observedAt != null ? observedAt : Instant.now();
    }
}
