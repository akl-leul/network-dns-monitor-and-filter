
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a single DNS or web-proxy log entry read from an external
 * log file.
 *
 * <p>Each entry stores details about a request made by a network device,
 * including the time of the request, the device's IP address, the domain
 * it tried to access, and the decision made by the filtering system.
 *
 * <p>This record is immutable, meaning that its values cannot be changed
 * after it has been created. The domain name is normalized to keep it in
 * a consistent format, and missing optional values are replaced with
 * suitable defaults.
 *
 * <p>The original log line is also stored without modification. This
 * allows administrators to review the original entry when investigating
 * problems or checking how a filtering decision was made.
 *
 * @param id           the unique identifier used to distinguish this log
 *                     entry from other entries; cannot be {@code null}
 * @param timestamp    the date and time when the request occurred; defaults
 *                     to {@link Instant#now()} if {@code null}
 * @param clientIp     the IP address of the device that made the request;
 *                     cannot be {@code null}
 * @param domain       the domain name requested by the device; normalized
 *                     using {@link Validators#normalizeDomain(String)}
 * @param decision     the result of the filtering process, such as allowing
 *                     or blocking the request; defaults to
 *                     {@link QueryDecision#ALLOWED} if {@code null}
 * @param sourceFormat the format of the original log file, such as
 *                     {@code "BIND"} or {@code "SQUID"}; trimmed before
 *                     saving and defaults to {@code "UNKNOWN"} if
 *                     {@code null}
 * @param rawLine      the original line from the log file, kept exactly as
 *                     it appeared in the file; defaults to an empty string
 *                     if {@code null}
 */
public record DnsLogEntry(
        String id,
        Instant timestamp,
        IPAddress clientIp,
        String domain,
        QueryDecision decision,
        String sourceFormat,
        String rawLine
) {
    /**
     * Checks the required values and prepares the information before
     * creating a new log entry.
     *
     * <p>The ID and client IP address must be provided and cannot be
     * {@code null}. The domain name is also normalized to make sure it
     * follows the expected format.
     *
     * <p>When optional values are missing, the constructor supplies
     * default values. The current date and time are used when no timestamp
     * is provided. A missing filtering decision defaults to
     * {@link QueryDecision#ALLOWED}, while a missing source format becomes
     * {@code "UNKNOWN"}. If the original log line is not provided, an
     * empty string is stored instead.
     *
     * <p>Any leading or trailing spaces in the source format are removed
     * before it is stored.
     *
     * @throws NullPointerException if {@code id} or {@code clientIp} is
     *                              {@code null}, or if the domain
     *                              normalization method rejects a
     *                              {@code null} domain
     * @throws IllegalArgumentException if the domain is not a valid
     *                                   domain name
     */
    public DnsLogEntry {
        id = Objects.requireNonNull(id, "id must not be null");
        timestamp = timestamp != null ? timestamp : Instant.now();
        clientIp = Objects.requireNonNull(clientIp, "clientIp must not be null");
        domain = Validators.normalizeDomain(domain);
        decision = decision != null ? decision : QueryDecision.ALLOWED;
        sourceFormat = sourceFormat != null ? sourceFormat.trim() : "UNKNOWN";
        rawLine = rawLine != null ? rawLine : "";
    }
}
