
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.Validators;
import java.time.Instant;
import java.util.Objects;

/**
 * Represents a DNS query that has been received and checked by the
 * application's filtering engine.
 *
 * <p>It stores the domain name requested by a device, the IP address of
 * the device that made the request, and the time the query was recorded.
 * It also keeps track of whether the request was allowed or blocked and
 * which filtering rule was responsible for the decision, if any.
 *
 * <p>This information helps the application keep track of DNS requests
 * and allows administrators to review which requests were blocked or
 * allowed by the filtering system.
 */
public class DnsQuery {

    private final String domain;
    private final IPAddress clientIp;
    private final Instant timestamp;
    private final boolean blocked;
    private final String matchedRule;

    /**
     * Creates a new DNS query record using the information provided.
     *
     * <p>The domain name is normalized using
     * {@link Validators#normalizeDomain(String)} so that it is stored in
     * a consistent format. The client IP address is required and cannot
     * be {@code null}.
     *
     * <p>If no timestamp is provided, the current date and time are used
     * automatically. The filtering result and matched rule are stored
     * exactly as provided.
     *
     * @param domain      the domain name requested by the device; normalized
     *                    using {@link Validators#normalizeDomain(String)}
     * @param clientIp    the IP address of the device that sent the DNS
     *                    query; cannot be {@code null}
     * @param timestamp   the date and time when the query was recorded;
     *                    defaults to {@link Instant#now()} if {@code null}
     * @param blocked     {@code true} if the filtering system blocked the
     *                    request, or {@code false} if the request was allowed
     * @param matchedRule the name or ID of the filtering rule that matched
     *                    the query, or {@code null} if no rule matched
     * @throws NullPointerException if {@code clientIp} is {@code null}, or
     *                              if domain normalization rejects a
     *                              {@code null} domain
     * @throws IllegalArgumentException if the domain is not a valid
     *                                   domain name
     */
    public DnsQuery(String domain, IPAddress clientIp, Instant timestamp, boolean blocked, String matchedRule) {
        this.domain = Validators.normalizeDomain(domain);
        this.clientIp = Objects.requireNonNull(clientIp, "clientIp must not be null");
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.blocked = blocked;
        this.matchedRule = matchedRule;
    }

    /**
     * Returns the normalized domain name that the device requested.
     *
     * <p>The returned value has already been cleaned up during the creation
     * of the DNS query, so it follows the standard format used by the
     * application.
     *
     * @return the normalized domain name from the DNS query
     */
    public String getDomain() {
        return domain;
    }

    /**
     * Returns the IP address of the device that sent the DNS query.
     *
     * <p>This address identifies the client device that made the request
     * and can be used when reviewing or tracking DNS activity.
     *
     * @return the client's {@link IPAddress}
     */
    public IPAddress getClientIp() {
        return clientIp;
    }

    /**
     * Returns the date and time when the DNS query was recorded.
     *
     * <p>This timestamp can be used to determine when the request occurred
     * and to arrange DNS query records in chronological order.
     *
     * @return the date and time of the query
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Checks whether the DNS query was blocked by the filtering system.
     *
     */
