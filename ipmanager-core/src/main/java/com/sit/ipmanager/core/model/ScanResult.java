package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Holds details about a single host discovered during a network scan.
 *
 * <p>Each result belongs to a parent {@link Scan} and records the host's IP
 * address, optional MAC address, hostname, vendor name, whether it responded to
 * the scan, and when the observation was made.
 *
 * <p>Because this is an immutable record, its values cannot be changed after it
 * is created. The constructor makes sure the required IDs and IP address are
 * present, trims extra spaces off the hostname and vendor fields, turns
 * {@code null} text values into empty strings, and records the current date and
 * time if no observation timestamp is supplied.
 *
 * @param id         the unique identifier for this scan result; cannot be
 *                   {@code null}
 * @param scanId     the identifier of the parent {@link Scan} that produced
 *                   this result; cannot be {@code null}
 * @param ipAddress  the IP address of the host seen during the scan; cannot be
 *                   {@code null}
 * @param macAddress the hardware MAC address of the discovered host, or
 *                   {@code null} if it could not be determined
 * @param hostname   the hostname associated with the host; trimmed before
 *                   saving, and {@code null} becomes an empty string
 * @param vendor     the manufacturer name associated with the host's MAC
 *                   address; trimmed before saving, and {@code null} becomes an
 *                   empty string
 * @param reachable  {@code true} if the host responded to the scan probe, or
 *                   {@code false} if it did not
 * @param observedAt the date and time when this host was observed; defaults to
 *                   {@link Instant#now()} if {@code null}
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
     * Checks that the required fields are present and cleans up optional values
     * when a new scan result is created.
     *
     * <p>The {@code id}, {@code scanId}, and {@code ipAddress} values cannot be
     * {@code null}. Extra spaces at the start or end of {@code hostname} and
     * {@code vendor} are removed, and {@code null} values are saved as empty
     * strings instead. If {@code observedAt} is {@code null}, the current date
     * and time are used automatically.
     *
     * @throws NullPointerException if {@code id}, {@code scanId}, or
     *                              {@code ipAddress} is {@code null}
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
