package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a DNS query event that has been intercepted or evaluated by the
 * filtering engine.
 *
 * <p>Records the normalized target domain, client IP address, evaluation
 * timestamp, whether the query was blocked, and the identifier or name of the
 * rule that matched (when applicable).
 */
public class DnsQuery {

    private final String domain;
    private final IPAddress clientIp;
    private final Instant timestamp;
    private final boolean blocked;
    private final String matchedRule;

    /**
     * Creates a DNS query record after normalizing the domain and validating the
     * client IP address.
     *
     * @param domain queried domain name; normalized via {@link Validators#normalizeDomain(String)}
     * @param clientIp IP address of the host that sent the query; must not be {@code null}
     * @param timestamp time the query was observed; defaults to {@link Instant#now()} if {@code null}
     * @param blocked {@code true} if the query was blocked, {@code false} if allowed
     * @param matchedRule rule name or ID that triggered the decision, or {@code null} if none matched
     * @throws NullPointerException if {@code clientIp} is {@code null} or domain normalization rejects {@code domain}
     * @throws IllegalArgumentException if {@code domain} is invalid
     */
    public DnsQuery(String domain, IPAddress clientIp, Instant timestamp, boolean blocked, String matchedRule) {
        this.domain = Validators.normalizeDomain(domain);
        this.clientIp = Objects.requireNonNull(clientIp, "clientIp must not be null");
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.blocked = blocked;
        this.matchedRule = matchedRule;
    }

    /**
     * Returns the normalized domain name requested by the query.
     *
     * @return the queried domain
     */
    public String getDomain() {
        return domain;
    }

    /**
     * Returns the IP address of the client that issued the query.
     *
     * @return the client's {@link IPAddress}
     */
    public IPAddress getClientIp() {
        return clientIp;
    }

    /**
     * Returns the timestamp when this query was recorded.
     *
     * @return the query timestamp
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Indicates whether this query was blocked by a filtering rule.
     *
     * @return {@code true} if blocked, {@code false} if allowed
     */
    public boolean isBlocked() {
        return blocked;
    }

    /**
     * Returns the rule that matched this query, if any.
     *
     * @return the matched rule identifier, or {@code null} if none was recorded
     */
    public String getMatchedRule() {
        return matchedRule;
    }

    /**
     * Formats the query as a single-line log summary showing timestamp, client,
     * domain, and allow/block outcome.
     *
     * @return formatted query string
     */
    @Override
    public String toString() {
        return "[" + timestamp + "] " + clientIp + " -> " + domain + " (" + (blocked ? "BLOCKED by " + matchedRule : "ALLOWED") + ")";
    }
}
