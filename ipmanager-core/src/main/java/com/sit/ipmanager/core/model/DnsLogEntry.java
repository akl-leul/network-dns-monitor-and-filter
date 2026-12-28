package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Immutable record representing a parsed DNS or web-proxy log entry imported
 * from an external log file.
 *
 * <p>Normalizes the queried domain name, provides sensible defaults for optional
 * metadata, and preserves the raw log line for auditing or troubleshooting.
 *
 * @param id unique identifier for this log entry; must not be {@code null}
 * @param timestamp time the query occurred; defaults to {@link Instant#now()} if {@code null}
 * @param clientIp IP address of the client that issued the query; must not be {@code null}
 * @param domain queried domain name; normalized via {@link Validators#normalizeDomain(String)}
 * @param decision filtering outcome for the query; defaults to {@link QueryDecision#ALLOWED} if {@code null}
 * @param sourceFormat label identifying the log format (for example, {@code "BIND"} or {@code "SQUID"}); defaults to {@code "UNKNOWN"} if {@code null}
 * @param rawLine original unparsed log line; defaults to an empty string if {@code null}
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
     * Validates required components and normalizes optional fields upon construction.
     *
     * @throws NullPointerException if {@code id} or {@code clientIp} is {@code null}, or if domain normalization rejects {@code domain}
     * @throws IllegalArgumentException if {@code domain} is invalid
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
