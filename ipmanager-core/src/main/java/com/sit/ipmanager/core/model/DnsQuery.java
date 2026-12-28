package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Holds details about a single DNS query that the filtering engine has
 * intercepted or checked.
 *
 * <p>This class keeps track of the cleaned-up domain name that was requested,
 * the IP address of the device that sent the query, when the query was seen,
 * whether it was allowed or blocked, and the name or ID of the filtering rule
 * that matched it (if any).
 */
public class DnsQuery {

    private final String domain;
    private final IPAddress clientIp;
    private final Instant timestamp;
    private final boolean blocked;
    private final String matchedRule;

    /**
     * Creates a new DNS query record, cleaning up the domain name and checking
     * that the client IP address is provided.
     *
     * <p>The domain name is passed through
     * {@link Validators#normalizeDomain(String)} so it is stored in a standard
     * format. If no timestamp is given ({@code null}), the current date and
     * time are recorded automatically.
     *
     * @param domain      the domain name that was requested; automatically
     *                    normalized via {@link Validators#normalizeDomain(String)}
     * @param clientIp    the IP address of the device that made the query;
     *                    cannot be {@code null}
     * @param timestamp   the date and time when the query was seen; defaults to
     *                    {@link Instant#now()} if {@code null}
     * @param blocked     {@code true} if the query was blocked by the filter,
     *                    or {@code false} if it was allowed through
     * @param matchedRule the name or ID of the rule that caused this decision,
     *                    or {@code null} if no rule matched
     * @throws NullPointerException     if {@code clientIp} is {@code null}, or
     *                                  if domain normalization rejects a
     *                                  {@code null} {@code domain}
     * @throws IllegalArgumentException if {@code domain} is not a valid domain
     *                                  name
     */
    public DnsQuery(String domain, IPAddress clientIp, Instant timestamp, boolean blocked, String matchedRule) {
        this.domain = Validators.normalizeDomain(domain);
        this.clientIp = Objects.requireNonNull(clientIp, "clientIp must not be null");
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.blocked = blocked;
        this.matchedRule = matchedRule;
    }

    /**
     * Gets the cleaned-up, normalized domain name that this query asked for.
     *
     * @return the queried domain name
     */
    public String getDomain() {
        return domain;
    }

    /**
     * Gets the IP address of the device that sent this DNS query.
     *
     * @return the client's {@link IPAddress}
     */
    public IPAddress getClientIp() {
        return clientIp;
    }

    /**
     * Gets the date and time when this DNS query was recorded.
     *
     * @return the query's timestamp
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Checks whether a filtering rule blocked this DNS query.
     *
     *
