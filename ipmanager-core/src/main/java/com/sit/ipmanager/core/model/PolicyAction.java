package com.sit.ipmanager.core.model;

/**
 * Enforcement action applied when a DNS query or traffic event matches a
 * {@link DomainPolicy}.
 *
 * <p>Allows policy evaluators to permit requests, block them, or record them
 * silently for auditing without altering resolution.
 */
public enum PolicyAction {

    /** Permits matching traffic or queries to proceed normally. */
    ALLOW,

    /** Rejects or sinks matching traffic or queries. */
    BLOCK,

    /** Records the match for auditing or monitoring without blocking or altering it. */
    LOG_ONLY
}
