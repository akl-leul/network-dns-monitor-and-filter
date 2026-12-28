package com.sit.ipmanager.core.model;

/**
 * Defines how the application responds when a DNS query matches a configured
 * DNS filtering rule.
 *
 * <p>Whenever the DNS filtering system inspects a domain name and finds a
 * matching rule, this mode determines whether the request should be allowed to
 * resolve normally or stopped from resolving.
 *
 * <p>Policy evaluation and DNS filtering components use this enum to make a
 * consistent decision about how to handle monitored DNS traffic.
 */
public enum BlockMode {

    /**
     * Permits matching DNS queries to proceed and resolve as normal.
     *
     * <p>When a rule uses this mode, the DNS filtering system lets the domain
     * request through without blocking or redirecting it.
     */
    ALLOW,

    /**
     * Stops matching DNS queries from resolving normally.
     *
     * <p>When a rule uses this mode, the DNS filtering system either rejects
     * the request or redirects it to a sinkhole so the domain cannot be
     * resolved as usual.
     */
    BLOCK
}
