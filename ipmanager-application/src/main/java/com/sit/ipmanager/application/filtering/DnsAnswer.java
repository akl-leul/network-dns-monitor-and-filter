package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.IPAddress;

/**
 * The DNS reply the filter should hand back for one query.
 *
 * @param domain      normalized query name
 * @param kind        forward, sinkhole address, or NXDOMAIN
 * @param matchedRule rule that blocked the query, or null when the query is forwarded
 * @param address     sinkhole address when {@code kind} is {@link Kind#SINKHOLE}
 */
public record DnsAnswer(String domain, Kind kind, String matchedRule, IPAddress address) {

    public enum Kind {
        FORWARD,
        SINKHOLE,
        NXDOMAIN
    }

    public static DnsAnswer forward(String domain) {
        return new DnsAnswer(domain, Kind.FORWARD, null, null);
    }

    public static DnsAnswer sinkhole(String domain, String matchedRule, IPAddress address) {
        return new DnsAnswer(domain, Kind.SINKHOLE, matchedRule, address);
    }

    public static DnsAnswer nxdomain(String domain, String matchedRule) {
        return new DnsAnswer(domain, Kind.NXDOMAIN, matchedRule, null);
    }
}
