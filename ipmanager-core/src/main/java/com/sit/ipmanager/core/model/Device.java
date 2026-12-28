package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a network device that the application has discovered and is
 * actively monitoring.
 *
 * <p>Each device entry keeps track of its IP address, MAC address, hostname,
 * current monitoring status, and the date and time it was last seen on the
 * network.
 *
 * <p>The IP address tells you where the device sits on the network, while the
 * MAC address identifies its physical network hardware. The hostname provides a
 * friendly, readable name whenever one is available.
 *
 * <p>The monitoring status shows whether the device is online, offline, or in
 * an unknown state. The last-seen timestamp helps the application know how
 * recently the device was observed.
 *
 * <p>Two {@code Device} objects are treated as equal when both their IP
 * address and MAC address match. Other details—like the hostname, status, and
 * last-seen timestamp—are ignored during comparison.
 */
public class Device {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private DeviceStatus status;
    private Instant lastSeen;

    /**
     * Creates a new device entry with the given network details and monitoring
     * state.
     *
     * <p>The IP address and MAC address are required and cannot be
     * {@code null}. The hostname is optional: any extra spaces at the start or
     * end are trimmed off, and passing {@code null} stores an empty string
     * instead.
     *
     * <p>If no status is provided, it defaults to {@link DeviceStatus#UNKNOWN}.
     * If no last-seen timestamp is provided, the current date and time are
     * recorded automatically.
     *
     * @param ipAddress  the IP address assigned to this device; cannot be
     *                   {@code null}
     * @param macAddress the MAC address of this device's network hardware;
     *                   cannot be {@code null}
     * @param hostname   an optional readable name for the device; trimmed before
     *                   saving, or stored as an empty string if {@code null}
     * @param status     the starting monitoring status; defaults to
     *                   {@link DeviceStatus#UNKNOWN} if {@code null}
     * @param lastSeen   the date and time this device was last spotted; defaults
     *                   to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if either {@code ipAddress} or
     *                              {@code macAddress} is {@code null}
     */
    public Device(IPAddress ipAddress, MacAddress macAddress, String hostname, DeviceStatus status, Instant lastSeen) {
        this.ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        this.macAddress = Objects.requireNonNull(macAddress, "macAddress must not be null");
        this.hostname = hostname != null ? hostname.trim() : "";
        this.status = status != null ? status : Device
