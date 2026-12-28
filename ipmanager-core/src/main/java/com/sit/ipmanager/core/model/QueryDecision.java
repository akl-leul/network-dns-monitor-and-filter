package com.sit.ipmanager.core.model;

/**
 * Outcome recorded for an evaluated DNS query.
 *
 * <p>Used by DNS logging, reporting, and filtering components to distinguish
 * normal resolutions from blocked, cached, or throttled requests.
 */
public enum QueryDecision {

    /** Query passed policy checks and was permitted to resolve. */
    ALLOWED,

    /** Query matched a block rule or policy and was rejected or sinkholed. */
    BLOCKED,

    /** Query was answered from a local or upstream cache without external lookup. */
    CACHED,

    /** Query was throttled or rejected due to exceeding a request-rate limit. */
    RATE_LIMITED
}
