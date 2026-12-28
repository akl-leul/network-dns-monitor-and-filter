package com.sit.ipmanager.core.model;

/**
 * Indicates how a network discovery or subnet scan was initiated.
 *
 * <p>Used by {@link Scan} records and scheduling components to distinguish
 * operator-requested scans from automated background runs.
 */
public enum ScanTrigger {

    /** Started explicitly by an administrator or user action. */
    MANUAL,

    /** Started automatically by a recurring schedule or timer. */
    SCHEDULED,

    /** Started automatically when the monitoring service or application boots. */
    STARTUP
}
