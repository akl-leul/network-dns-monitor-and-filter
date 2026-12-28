package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable record representing a single host observation recorded during a
 * network scan.
 *
 * <p>Links a discovered {@link IPAddress} and optional {@link MacAddress} back
 * to its parent scan run while preserving trimmed hostname and vendor metadata,
 * reachability state, and observation time.
 *
 * @param id unique identifier for this scan result; must not be {@code null}
 * @param scanId identifier of the parent {@link Scan} execution; must not be {@code null}
 * @param ipAddress IPv4 address probed during the scan; must not be {@code null}
 * @param macAddress hardware MAC address if resolved, or {@code null} if unavailable
 * @param hostname resolved host label; trimmed and defaults to an empty string if {@code null}
 * @param vendor hardware manufacturer name (typically from OUI lookup); trimmed and defaults to an empty string if {@code null}
 * @param reachable {@code true} if the host responded to the probe, {@code false} otherwise
 * @param observedAt timestamp when the result was recorded; defaults to {@link Instant#now()} if {@code null}
 */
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
    /**
     * Validates required identifiers and normalizes optional text and timestamp
     * fields upon construction.
     *
     * @throws NullPointerException if {@code id}, {@code scanId}, or {@code ipAddress} is {@code null}
     */
    public ScanResult {
        id = Objects.requireNonNull(id, "id must not be null");
        scanId = Objects.requireNonNull(scanId, "scanId must not be null");
        ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        hostname = hostname != null ? hostname.trim() : "";
        vendor = vendor != null ? vendor.trim() : "";
        observedAt = observedAt != null ? observedAt : Instant.now();
    }
}
