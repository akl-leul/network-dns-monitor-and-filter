```java
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a network device that is discovered and monitored by the
 * application.
 *
 * <p>Each device record stores the device's IP address, MAC address,
 * hostname, current monitoring status, and the date and time when the
 * device was last detected on the network.
 *
 * <p>The IP address identifies the device's network address, while the
 * MAC address identifies its network hardware. The hostname provides
 * a readable name for the device when one is available.
 *
 * <p>The monitoring status indicates whether the device is online,
 * offline, or in an unknown state. The last-seen timestamp helps the
 * application determine when the device was most recently observed.
 *
 * <p>Two {@code Device} objects are considered equal when both their
 * IP addresses and MAC addresses match. Other information, such as the
 * hostname, status, and last-seen time, is not used when comparing devices.
 */
public class Device {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private DeviceStatus status;
    private Instant lastSeen;

    /**
     * Creates a new device record using the supplied network information
     * and monitoring details.
     *
     * <p>The IP address and MAC address are required and must not be
     * {@code null}. The hostname is optional. If it is provided, unnecessary
     * spaces at the beginning and end are removed. If it is {@code null},
     * an empty string is stored instead.
     *
     * <p>If no monitoring status is provided, the device is assigned
     * {@link DeviceStatus#UNKNOWN}. If no last-seen timestamp is provided,
     * the current date and time are used.
     *
     * @param ipAddress  the IP address assigned to the device; must not be
     *                   {@code null}
     * @param macAddress the MAC address of the device's network hardware;
     *                   must not be {@code null}
     * @param hostname   an optional name used to identify the device;
     *                   trimmed before storage, or replaced with an empty
     *                   string if {@code null}
     * @param status     the initial monitoring status of the device;
     *                   defaults to {@link DeviceStatus#UNKNOWN} if
     *                   {@code null}
     * @param lastSeen   the date and time when the device was last detected;
     *                   defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if {@code ipAddress} or
     *                               {@code macAddress} is {@code null}
     */
    public Device(IPAddress ipAddress, MacAddress macAddress, String hostname, DeviceStatus status, Instant lastSeen) {
        this.ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        this.macAddress = Objects.requireNonNull(macAddress, "macAddress must not be null");
        this.hostname = hostname != null ? hostname.trim() : "";
        this.status = status != null ? status : DeviceStatus.UNKNOWN;
        this.lastSeen = lastSeen != null ? lastSeen : Instant.now();
    }

    /**
     * Creates a new device record with an initial online status and the
     * current
