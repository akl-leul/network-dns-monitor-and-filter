\package com.sit.ipmanager.core.model;

/**
 * Shows whether a network device being tracked by the monitor can currently be
 * reached.
 *
 * <p>Device models, discovery scans, and alerting rules use these values to
 * tell at a glance whether a host is active on the network, unreachable, or not
 * yet checked.
 */
public enum DeviceStatus {

    /**
     * Means the device responded to recent monitoring checks and is currently
     * active on the network.
     */
    ONLINE,

    /**
     * Means the device did not respond within the expected check-in time or is
     * already known to be unreachable.
     */
    OFFLINE,

    /**
     * Means the device's status has not been determined yet, or there is no
     * recent check data available to tell whether it is reachable.
     */
    UNKNOWN
}
