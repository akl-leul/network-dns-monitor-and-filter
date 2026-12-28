package com.sit.ipmanager.core.model;

/**
 * Defines what the application should do when a DNS query or network traffic
 * event matches a {@link DomainPolicy}.
 *
 * <p>Policy evaluators use this value to decide how to handle matching
 * requests. Depending on the action chosen, a request can be allowed through,
 * blocked, or simply logged for monitoring without being stopped.
 */
public enum PolicyAction {

    /**
     * Lets a matching DNS query or traffic event go through as normal.
     *
     * <p>When this action is used, nothing is blocked or altered for the
     * matching request.
     */
    ALLOW,

    /**
     * Stops a matching DNS query or traffic event from going through normally.
     *
     * <p>Depending on how policy enforcement is configured, the request may be
     * rejected outright or redirected to a sink.
     */
    BLOCK,

    /**
     * Logs a matching DNS query or traffic event for auditing and monitoring
     * purposes only.
     *
     * <p>The match is recorded so administrators can review it, while the
     * request itself is allowed to continue normally without being blocked.
     */
    LOG_ONLY
}
