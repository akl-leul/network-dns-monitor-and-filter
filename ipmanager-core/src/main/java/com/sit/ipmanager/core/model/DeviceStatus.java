package com.sit.ipmanager.core.model;

/**
 * Current reachability status of a network device tracked by the monitor.
 *
 * <p>Used by device models, discovery scans, and alerting rules to indicate
 * whether a host is active, unreachable, or has not yet been classified.
 */
public enum DeviceStatus {

    /** Responded to recent monitoring checks and is considered active. */
    ONLINE,

    /** Failed to respond within the expected window or is known to be unreachable. */
    OFFLINE,

    /** Status has not been determined yet or no recent probe data is available. */
    UNKNOWN
}
