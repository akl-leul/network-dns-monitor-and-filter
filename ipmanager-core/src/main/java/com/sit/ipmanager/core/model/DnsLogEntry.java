package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/** Represents a parsed DNS or web-proxy log entry imported from an external log file. */
public record DnsLogEntry(
        String id,
        Instant timestamp,
        IPAddress clientIp,
        String domain,
        QueryDecision decision,
        String sourceFormat,
        String rawLine
) {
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
