package com.sit.ipmanager.core.model;

/**
 * Severity level assigned to an alert generated during network monitoring.
 *
 * <p>Ordered from lowest to highest urgency so callers can filter, sort, or
 * escalate alerts consistently.
 */
public enum AlertSeverity {

    /** Informational notice; no immediate action is required. */
    INFO,

    /** Potential issue or anomaly that merits review. */
    WARNING,

    /** Urgent condition requiring prompt investigation or intervention. */
    CRITICAL
}
