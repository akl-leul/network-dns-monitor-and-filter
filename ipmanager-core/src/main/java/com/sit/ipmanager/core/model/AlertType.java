package com.sit.ipmanager.core.model;

/**
 * Lists the types of network events that can trigger a monitoring alert in the
 * application.
 *
 * <p>Each value stands for a specific problem or condition worth flagging, such
 * as two devices sharing the same IP address, a device going offline, an
 * unrecognized device joining the network, or activity that breaks a security
 * rule.
 *
 * <p>Using these categories makes it easier for alert classes, filtering rules,
 * and reports to recognize, group, and handle related network issues in a
 * consistent way.
 */
public enum AlertType {

    /**
     * Triggered when two or more devices appear to be using the same IP address
     * at the same time.
     *
     * <p>IP conflicts can disrupt communication because network traffic may not
     * reach the intended device reliably.
     */
    DUPLICATE_IP,

    /**
     * Triggered when a monitored device fails to respond within the expected
     * check-in window.
     *
     * <p>This usually means the device was powered off, unplugged, lost its
     * network connection, or became unreachable for some other reason.
     */
    DEVICE_OFFLINE,

    /**
     * Triggered when a device with an unrecognized or unregistered MAC address
     * or IP address appears on the network.
     *
     * <p>This helps administrators spot devices that are not in the system's
     * records and decide whether they should be authorized or investigated.
     */
    UNKNOWN_DEVICE,

    /**
     * Triggered when network traffic or device behavior breaks a security rule
     * or access policy configured in the application.
     *
     * <p>This flags activity that does not follow the network's security
     * requirements so administrators can review it and take action if needed.
     */
    POLICY_VIOLATION
}
