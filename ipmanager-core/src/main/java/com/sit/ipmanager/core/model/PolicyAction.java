
package com.sit.ipmanager.core.model;

/**
 * Defines the action to take when a DNS query or network traffic event matches
 * a {@link DomainPolicy}.
 *
 * <p>Policy evaluators use this value to decide how matching requests should
 * be handled. Depending on the selected action, a request can be allowed,
 * blocked, or recorded for monitoring purposes without being blocked.
 */
public enum PolicyAction {

    /**
     * Allows a matching DNS query or traffic event to continue normally.
     *
     * <p>No blocking action is applied to the matching request.
     */
    ALLOW,

    /**
     * Blocks a matching DNS query or traffic event from proceeding normally.
     *
     * <p>The request may be rejected or redirected to a sink, depending on
     * how the policy enforcement is implemented.
     */
    BLOCK,

    /**
     * Records a matching DNS query or traffic event for auditing and monitoring.
     *
     * <p>The match is logged without blocking the request or changing its
     * normal handling.
     */
    LOG_ONLY
}
