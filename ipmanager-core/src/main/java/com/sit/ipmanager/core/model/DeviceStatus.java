
package com.sit.ipmanager.core.model;

/**
 * Represents the current connection status of a network device being
 * monitored by the application.
 *
 * <p>This status helps the application determine whether a device is
 * currently reachable on the network. It is used by device records,
 * network discovery scans, and alerting rules to identify devices that
 * are active, unreachable, or have not been checked yet.
 */
public enum DeviceStatus {

    /**
     * Indicates that the device is currently reachable on the network.
     *
     * <p>This status is used when the device responds successfully to
     * recent monitoring checks.
     */
    ONLINE,

    /**
     * Indicates that the device is currently unreachable on the network.
     *
     * <p>This status is used when the device does not respond within the
     * expected check-in time or is already known to be unavailable.
     */
    OFFLINE,

    /**
     * Indicates that the device's connection status is not currently known.
     *
     * <p>This may happen when the device has not been checked yet or when
     * there is not enough recent monitoring information to determine
     * whether it is online or offline.
     */
    UNKNOWN
}
