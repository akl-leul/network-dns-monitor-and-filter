
package com.sit.ipmanager.core.model;

/**
 * Defines the level at which a filtering rule or {@link DomainPolicy} applies
 * within the monitored network.
 *
 * <p>Each scope determines which devices or network areas are affected when
 * a rule matches traffic or a DNS query. The available scopes range from
 * the entire network to an individual device.
 *
 * <p>These scope levels can also help policy engines determine which rule
 * takes precedence when multiple rules match the same traffic.
 */
public enum RuleScopeType {

    /**
     * Applies a rule across the entire monitored network.
     *
     * <p>Every monitored host and subnet is included in this scope,
     * regardless of its individual device or group membership.
     */
    GLOBAL,

    /**
     * Applies a rule to devices within a specific IPv4 subnet or CIDR range.
     *
     * <p>Only hosts whose IP addresses belong to the specified subnet
     * are affected by the rule.
     */
    SUBNET,

    /**
     * Applies a rule to devices that belong to a particular logical
     * {@link DeviceGroup}.
     *
     * <p>This scope allows policies to target a selected group of devices
     * rather than the entire network or a specific subnet.
     */
    DEVICE_GROUP,

    /**
     * Applies a rule to one specific network device.
     *
     * <p>The device can be identified using its MAC address or IP address,
     * allowing a rule to target an individual host.
     */
    DEVICE
}
