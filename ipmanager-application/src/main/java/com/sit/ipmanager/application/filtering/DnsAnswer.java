package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.IPAddress;

/**
 * Represents the DNS response that the filtering system should return
 * for a particular domain query.
 *
 * <p>The record contains the requested domain, the type of response,
 * the filtering rule responsible for blocking the query (if any), and
 * the IP address to return when a sinkhole response is used.</p>
 *
 * <p>There are three possible response types:</p>
 * <ul>
 *     <li>{@link Kind#FORWARD} - allows the query to be forwarded upstream.</li>
 *     <li>{@link Kind#SINKHOLE} - redirects the query to a configured IP address.</li>
 *     <li>{@link Kind#NXDOMAIN} - indicates that the requested domain does not exist.</li>
 * </ul>
 *
 * @param domain normalized domain name included in the DNS query
 * @param kind type of DNS response to return
 * @param matchedRule name of the rule that blocked the query, or null
 *                    when the query is forwarded
 * @param address sinkhole IP address when the response kind is
 *                {@link Kind#SINKHOLE}; otherwise, null
 */
public record DnsAnswer(String domain, Kind kind, String matchedRule, IPAddress address) {

    /**
     * Defines the possible types of DNS responses produced by the filter.
     */
    public enum Kind {

        /**
         * Indicates that the DNS query is allowed and should be forwarded
         * to an upstream DNS server.
         */
        FORWARD,

        /**
         * Indicates that the DNS query is blocked and should be redirected
         * to a configured sinkhole IP address.
         */
        SINKHOLE,

        /**
         * Indicates that the DNS query is blocked and should receive an
         * NXDOMAIN response, meaning the requested domain does not exist.
         */
        NXDOMAIN
    }

    /**
     * Creates a DNS answer for a query that is allowed by the filtering system.
     *
     * <p>The response is marked as FORWARD because the query should be sent
     * to an upstream DNS server. No blocking rule or sinkhole address is
     * associated with this response.</p>
     *
     * @param domain normalized domain name to forward
     * @return a DNS answer with the FORWARD response kind
     */
    public static DnsAnswer forward(String domain) {
        return new DnsAnswer(domain, Kind.FORWARD, null, null);
    }

    /**
     * Creates a DNS answer that redirects a blocked domain query to a
     * specified sinkhole IP address.
     *
     * @param domain normalized domain name that was blocked
     * @param matchedRule rule responsible for blocking the query
     * @param address IP address to which the query should be redirected
     * @return a DNS answer with the SINKHOLE response kind
     */
    public static DnsAnswer sinkhole(String domain, String matchedRule, IPAddress address) {
        return new DnsAnswer(domain, Kind.SINKHOLE, matchedRule, address);
    }

    /**
     * Creates a DNS answer indicating that a blocked domain does not exist.
     *
     * <p>The response is marked as NXDOMAIN and includes the rule that
     * caused the query to be blocked. No sinkhole address is needed for
     * this type of response.</p>
     *
     * @param domain normalized domain name that was blocked
     * @param matchedRule rule responsible for blocking the query
     * @return a DNS answer with the NXDOMAIN response kind
     */
    public static DnsAnswer nxdomain(String domain, String matchedRule) {
        return new DnsAnswer(domain, Kind.NXDOMAIN, matchedRule, null);
    }
}
