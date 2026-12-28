package com.sit.ipmanager.core.model;

/**
 * Indicates whether a network device being tracked by the monitor is currently
 * reachable.
 *
 * <p>Device models, discovery scans, and alerting rules use these values to
 * show quickly whether a host is active on the network, unreachable, or has not
 * been checked yet.
 */
public enum DeviceStatus {

    /**
     * The device responded to recent monitoring checks and is considered active
     * on the network.
     */
    ONLINE,

    /**
     * The device did not respond within the expected check-in window, or it is
     * already known to be unreachable.
     */
    OFFLINE,

    /**
     * The device's status has not been determined yet, or there is not enough
     * recent check data to know whether it is reachable.
     */
    UNKNOWN
}
