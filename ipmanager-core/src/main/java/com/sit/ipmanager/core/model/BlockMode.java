package com.sit.ipmanager.core.model;

/**
 * Action mode for a DNS filtering rule, indicating whether matching domain
 * queries should pass through or be rejected.
 *
 * <p>Used by policy evaluation and filter engines to decide how to handle
 * monitored DNS traffic.
 */
public enum BlockMode {

    /** Permits matching domain queries to resolve normally. */
    ALLOW,

    /** Rejects or sinks matching domain queries instead of resolving them. */
    BLOCK
}
