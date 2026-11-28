package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/** Represents an intercepted or evaluated DNS query event. */
public class DnsQuery {

    private final String domain;
    private final IPAddress clientIp;
    private final Instant timestamp;
    private final boolean blocked;
    private final String matchedRule;

    public DnsQuery(String domain, IPAddress clientIp, Instant timestamp, boolean blocked, String matchedRule) {
        this.domain = Validators.normalizeDomain(domain);
        this.clientIp = Objects.requireNonNull(clientIp, "clientIp must not be null");
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.blocked = blocked;
        this.matchedRule = matchedRule;
    }

    public String getDomain() {
        return domain;
    }

    public IPAddress getClientIp() {
        return clientIp;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public String getMatchedRule() {
        return matchedRule;
    }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + clientIp + " -> " + domain + " (" + (blocked ? "BLOCKED by " + matchedRule : "ALLOWED") + ")";
    }
}
