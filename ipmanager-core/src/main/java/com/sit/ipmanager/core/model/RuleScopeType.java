package com.sit.ipmanager.core.model;

/**
 * Defines how broadly a filtering rule or {@link DomainPolicy} applies across
 * the monitored network.
 *
 * <p>Each scope controls which devices or parts of the network are affected
 * when a rule matches DNS queries or network traffic, ranging from the entire
 * network down to one specific device.
 *
 * <p>Policy engines can also use these scope levels to decide which rule wins
 * when more than one rule matches the same traffic.
 */
public enum RuleScopeType {

    /**
     * Applies a rule to the entire monitored network.
     *
     * <p>Every monitored host and subnet falls under this scope, no matter what
     * individual device or group it belongs to.
     */
    GLOBAL,

    /**
     * Applies a rule to devices inside a specific IPv4 subnet or CIDR range.
     *
     * <p>Only hosts whose IP addresses fall within that subnet are affected by
     * the rule.
     */
    SUBNET,

    /**
     * Applies a rule to devices belonging to a specific {@link DeviceGroup}.
     *
     * <p>This lets policies target a chosen set of devices instead of the
     * whole network or a single subnet.
     */
    DEVICE_GROUP,

    /**
     * Applies a rule to one individual network device.
     *
     * <p>The target device can be identified by its MAC address or IP address,
     * letting a rule control a single host directly.
     */
    DEVICE
}
