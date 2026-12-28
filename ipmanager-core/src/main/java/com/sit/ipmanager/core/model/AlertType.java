package com.sit.ipmanager.core.model;

/**
 * Categorizes the network events that trigger monitoring alerts.
 *
 * <p>Used by alert types, filtering rules, and reporting layers to group related
 * anomalies consistently.
 */
public enum AlertType {

    /** Two or more hosts appear to claim the same IP address simultaneously. */
    DUPLICATE_IP,

    /** A tracked device stopped responding within the expected monitoring window. */
    DEVICE_OFFLINE,

    /** An unrecognized or uncatalogued MAC/IP address appeared on the network. */
    UNKNOWN_DEVICE,

    /** Traffic or host behavior breached a configured security or access policy. */
    POLICY_VIOLATION
}
