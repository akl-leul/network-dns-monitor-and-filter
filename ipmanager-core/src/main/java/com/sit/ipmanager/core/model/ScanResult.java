
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents one host observation recorded during a network scan.
 *
 * <p>Each result is associated with a parent {@link Scan} and stores the
 * discovered host's IP address, optional MAC address, hostname, vendor
 * information, reachability status, and the time the observation was recorded.
 *
 * <p>This record is immutable. Its constructor checks that the required
 * identifiers and IP address are not {@code null}. It also removes leading
 * and trailing whitespace from the hostname and vendor fields, replaces
 * {@code null} text values with empty strings, and supplies the current time
 * when no observation timestamp is provided.
 *
 * @param id unique identifier for this scan result; must not be {@code null}
 * @param scanId identifier of the parent {@link Scan}; must not be {@code null}
 * @param ipAddress IP address of the host observed during the scan; must not be {@code null}
 * @param macAddress MAC address of the discovered host, or {@code null} if it could not be determined
 * @param hostname hostname associated with the discovered host; leading and trailing whitespace is removed, and {@code null} becomes an empty string
 * @param vendor manufacturer name associated with the host's MAC address; leading and trailing whitespace is removed, and {@code null} becomes an empty string
 * @param reachable {@code true} if the host responded to the scan probe, or {@code false} otherwise
 * @param observedAt time when this observation was recorded; defaults to {@link Instant#now()} if {@code null}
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
     * Creates a scan result after checking required values and normalizing
     * optional fields.
     *
     * <p>The {@code id}, {@code scanId}, and {@code ipAddress} values are
     * required and cause a {@link NullPointerException} if they are
     * {@code null}. The hostname and vendor values are trimmed of leading
     * and trailing whitespace, with {@code null} values replaced by empty
     * strings. If {@code observedAt} is {@code null}, the current time is
     * used as the observation timestamp.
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
