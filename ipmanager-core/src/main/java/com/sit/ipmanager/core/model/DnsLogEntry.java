
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a single DNS or web-proxy log entry collected from an external
 * log file.
 *
 * <p>Each entry stores information about a DNS or web request, including
 * when it happened, the IP address of the device that made the request,
 * the domain that was requested, and the decision made by the filtering
 * system.
 *
 * <p>This record is immutable, which means its values cannot be changed
 * after it has been created. The domain name is also normalized into a
 * standard format to keep the stored data consistent.
 *
 * <p>Optional fields are given default values when they are missing.
 * The original log line is kept so administrators can check the original
 * information later when investigating problems or reviewing log entries.
 *
 * @param id           the unique identifier used to distinguish this log entry
 *                     from other entries; cannot be {@code null}
 * @param timestamp    the date and time when the DNS or web request occurred;
 *                     defaults to {@link Instant#now()} if {@code null}
 * @param clientIp     the IP address of the device that made the request;
 *                     cannot be {@code null}
 * @param domain       the domain name requested by the device; normalized
 *                     using {@link Validators#normalizeDomain(String)}
 * @param decision     the result of the filtering process, such as allowing
 *                     or blocking the request; defaults to
 *                     {@link QueryDecision#ALLOWED} if {@code null}
 * @param sourceFormat the format of the log file from which this entry was
 *                     collected, such as {@code "BIND"} or {@code "SQUID"};
 *                     trimmed before saving and defaults to
 *                     {@code "UNKNOWN"} if {@code null}
 * @param rawLine      the original log line exactly as it appeared in the
 *                     source file; defaults to an empty string if
 *                     {@code null}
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
     * Validates the required information and prepares the values before
     * creating a new DNS log entry.
     *
     * <p>The ID and client IP address are required and cannot be
     * {@code null}. The domain name is passed through the normalization
     * method to make sure it follows a standard format.
     *
     * <p>If optional values are missing, the constructor supplies default
     * values. These include the current date and time, an allowed filtering
     * decision, {@code "UNKNOWN"} as the source format, and an empty string
     * for the original log line. Any extra spaces around the source format
     * are also removed.
     *
     * @throws NullPointerException if {@code id} or {@code clientIp} is
     *                              {@code null}, or if {@code domain} is
     *                              {@code null} and the normalization method
     *                              rejects it
     * @throws IllegalArgumentException if {@code domain} is not a valid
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
