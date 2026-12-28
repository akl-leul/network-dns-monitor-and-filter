package com.sit.ipmanager.core.model;

/**
 * Scope level at which a filtering rule or {@link DomainPolicy} is evaluated.
 *
 * <p>Ordered from broadest to narrowest coverage so policy engines can resolve
 * precedence when multiple rules match the same traffic.
 */
public enum RuleScopeType {

    /** Applies network-wide across all monitored hosts and subnets. */
    GLOBAL,

    /** Applies to hosts inside a specific IPv4 subnet or CIDR range. */
    SUBNET,

    /** Applies to members of a logical {@link DeviceGroup}. */
    DEVICE_GROUP,

    /** Applies to a single device identified by MAC or IP address. */
    DEVICE
}
