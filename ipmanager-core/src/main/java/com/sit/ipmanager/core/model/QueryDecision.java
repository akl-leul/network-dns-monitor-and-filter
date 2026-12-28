
package com.sit.ipmanager.core.model;

/**
 * Represents the final outcome of a DNS query after it has been evaluated
 * by the application's DNS handling and filtering components.
 *
 * <p>This value is used when recording DNS activity and generating reports.
 * It helps distinguish between queries that were allowed, blocked, answered
 * from a cache, or limited because too many requests were made.
 */
public enum QueryDecision {

    /**
     * Indicates that the DNS query passed the applicable policy checks
     * and was allowed to proceed with resolution.
     *
     * <p>No blocking rule prevented the query from being processed.
     */
    ALLOWED,

    /**
     * Indicates that the DNS query matched a blocking rule or policy
     * and was not allowed to proceed normally.
     *
     * <p>The query may be rejected or redirected to a sinkhole, depending
     * on the DNS filtering implementation.
     */
    BLOCKED,

    /**
     * Indicates that the DNS query received an answer from a cache rather
     * than requiring a new external DNS lookup.
     *
     * <p>The cached response may come from a local cache or an upstream
     * DNS cache.
     */
    CACHED,

    /**
     * Indicates that the DNS query was limited or rejected because the
     * number of requests exceeded an allowed rate.
     *
     * <p>This decision helps prevent excessive requests from overwhelming
     * the DNS service.
     */
    RATE_LIMITED
}
