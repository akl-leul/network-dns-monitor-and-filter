package com.sit.ipmanager.core.model;

/**
 * Defines how a network discovery or subnet scan was started.
 *
 * <p>{@link Scan} records and related scheduling components use this enum to
 * indicate whether a scan was started manually by a person or triggered
 * automatically by the application.
 */
public enum ScanTrigger {

    /**
     * Started manually through a user or administrator action.
     */
    MANUAL,

    /**
     * Started automatically by a recurring schedule or timer.
     */
    SCHEDULED,

    /**
     * Started automatically when the monitoring service or application
     * launched.
     */
    STARTUP
}
