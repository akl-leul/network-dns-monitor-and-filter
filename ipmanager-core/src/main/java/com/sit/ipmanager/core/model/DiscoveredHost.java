
package com.sit.ipmanager.core.model;

/**
 * Represents the current connection status of a network device monitored
 * by the application.
 *
 * <p>This status helps the application identify whether a device is
 * currently available on the network. It is used by device records,
 * network discovery scans, and alerting rules to show whether a device
 * is reachable, unreachable, or has not been checked yet.
 */
public enum DeviceStatus {

    /**
     * Indicates that the device is currently active and reachable on
     * the network.
     *
     * <p>This status is assigned when the device responds successfully
     * to recent monitoring checks.
     */
    ONLINE,

    /**
     * Indicates that the device is currently unavailable or cannot be
     * reached on the network.
     *
     * <p>This status is used when the device fails to respond within
     * the expected check-in time or is already known to be unreachable.
     */
    OFFLINE,

    /**
     * Indicates that the current connection status of the device is
     * not yet known.
     *
     * <p>This usually happens when the device has not been checked yet
     * or when there is not enough recent monitoring information to
     * determine whether the device is online or offline.
     */
    UNKNOWN
}
