package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Holds a single DNS or web-proxy log entry that has been read from an
 * external log file.
 *
 * <p>Because this is an immutable record, its values cannot be changed after
 * creation. It cleans up the queried domain name into a standard format, fills
 * in sensible defaults for any missing optional details, and keeps the original
 * raw log line around so administrators can audit or troubleshoot entries
 * later.
 *
 * @param id           the unique identifier for this log entry; cannot be
 *                     {@code null}
 * @param timestamp    the date and time when the query happened; defaults to
 *                     {@link Instant#now()} if {@code null}
 * @param clientIp     the IP address of the device that made the query; cannot
 *                     be {@code null}
 * @param domain       the domain name that was queried; automatically cleaned
 *                     up using {@link Validators#normalizeDomain(String)}
 * @param decision     the filtering outcome for this query (for example,
 *                     allowed or blocked); defaults to
 *                     {@link QueryDecision#ALLOWED} if {@code null}
 * @param sourceFormat a short label naming the format of the source log file
 *                     (such as {@code "BIND"} or {@code "SQUID"}); trimmed
 *                     before saving and defaults to {@code "UNKNOWN"} if
 *                     {@code null}
 * @param rawLine      the original, unparsed line exactly as it appeared in the
 *                     log file; defaults to an empty string if {@code null}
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
     * Checks that the required values are present, cleans up the domain name,
     * and fills in default values for any missing optional fields when a new
     * log entry is created.
     *
     * <p>The entry ID and client IP address cannot be {@code null}. Extra
     * spaces are trimmed off the source format label, and missing optional
     * values fall back to the current timestamp, {@link QueryDecision#ALLOWED},
     * {@code "UNKNOWN"}, or an empty raw line as appropriate.
     *
     * @throws NullPointerException     if {@code id} or {@code clientIp} is
     *                                  {@code null}, or if domain normalization
     *                                  rejects a {@code null} {@code domain}
     * @throws IllegalArgumentException if {@code domain} is not a valid domain
     *                                  name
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
