package com.sit.ipmanager.core.model;

/**
 * Represents the final decision for a DNS query after the application's DNS
 * handling and filtering components finish checking it.
 *
 * <p>This enum is used when logging DNS activity and building reports so
 * administrators can easily tell whether a query was allowed through, blocked,
 * served from a cache, or stopped because too many requests arrived too
 * quickly.
 */
public enum QueryDecision {

    /**
     * The DNS query passed all applicable policy checks and was allowed to
     * resolve normally.
     *
     * <p>No blocking rule stopped this query from being processed.
     */
    ALLOWED,

    /**
     * The DNS query matched a blocking rule or policy and was stopped from
     * resolving normally.
     *
     * <p>Depending on how DNS filtering is set up, the query may be rejected
     * outright or redirected to a sinkhole.
     */
    BLOCKED,

    /**
     * The DNS query was answered directly from a cache instead of sending a new
     * lookup to an external DNS server.
     *
     * <p>That cached answer may have come from a local cache or an upstream DNS
     * cache.
     */
    CACHED,

    /**
     * The DNS query was throttled or rejected because the client sent more
     * requests than the allowed rate limit permits.
     *
     * <p>This helps keep a flood of requests from overloading the DNS service.
     */
    RATE_LIMITED
}
