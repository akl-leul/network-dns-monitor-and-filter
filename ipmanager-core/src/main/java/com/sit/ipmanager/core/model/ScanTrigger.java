
package com.sit.ipmanager.core.model;

/**
 * Specifies how a network discovery or subnet scan was started.
 *
 * <p>This enum is used by {@link Scan} and related scheduling components to
 * identify whether a scan was requested manually or started automatically
 * by the application.
 */
public enum ScanTrigger {

    /**
     * Indicates that the scan was started manually through an administrator
     * or user action.
     */
    MANUAL,

    /**
     * Indicates that the scan was started automatically by a recurring
     * schedule or timer.
     */
    SCHEDULED,

    /**
     * Indicates that the scan was started automatically when the monitoring
     * service or application was launched.
     */
    STARTUP
}
