package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a network host tracked by the monitor.
 *
 * <p>Stores the device's IP and MAC addresses, an optional trimmed hostname,
 * its current reachability status, and the timestamp of its most recent sighting.
 * Equality and hashing are based on the {@code (ipAddress, macAddress)} pair.
 */
public class Device {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private DeviceStatus status;
    private Instant lastSeen;

    /**
     * Creates a device record with explicit status and last-seen metadata.
     *
     * @param ipAddress IP address assigned to the device; must not be {@code null}
     * @param macAddress hardware MAC address of the device; must not be {@code null}
     * @param hostname optional host label; trimmed and defaults to an empty string if {@code null}
     * @param status initial reachability status; defaults to {@link DeviceStatus#UNKNOWN} if {@code null}
     * @param lastSeen timestamp of the last observed activity; defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if {@code ipAddress} or {@code macAddress} is {@code null}
     */
    public Device(IPAddress ipAddress, MacAddress macAddress, String hostname, DeviceStatus status, Instant lastSeen) {
        this.ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        this.macAddress = Objects.requireNonNull(macAddress, "macAddress must not be null");
        this.hostname = hostname != null ? hostname.trim() : "";
        this.status = status != null ? status : DeviceStatus.UNKNOWN;
        this.lastSeen = lastSeen != null ? lastSeen : Instant.now();
    }

    /**
     * Creates an online device record with the current timestamp.
     *
     * @param ipAddress IP address assigned to the device; must not be {@code null}
     * @param macAddress hardware MAC address of the device; must not be {@code null}
     * @param hostname optional host label; trimmed and defaults to an empty string if {@code null}
     */
    public Device(IPAddress ipAddress, MacAddress macAddress, String hostname) {
        this(ipAddress, macAddress, hostname, DeviceStatus.ONLINE, Instant.now());
    }

    /**
     * Returns the IP address associated with this device.
     *
     * @return the device's {@link IPAddress}
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }

    /**
     * Returns the MAC address associated with this device.
     *
     * @return the device's {@link MacAddress}
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Returns the trimmed hostname for this device.
     *
     * @return the hostname, or an empty string if none was provided
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * Returns the device's current monitoring status.
     *
     * @return the current {@link DeviceStatus}
     */
    public DeviceStatus getStatus() {
        return status;
    }

    /**
     * Updates the device's monitoring status.
     *
     * @param status new status value; defaults to {@link DeviceStatus#UNKNOWN} if {@code null}
     */
    public void setStatus(DeviceStatus status) {
        this.status = status != null ? status : DeviceStatus.UNKNOWN;
    }

    /**
     * Returns the timestamp when this device was last observed.
     *
     * @return the last-seen timestamp
     */
    public Instant getLastSeen() {
        return lastSeen;
    }

    /**
     * Updates the timestamp when this device was last observed.
     *
     * @param lastSeen new timestamp; defaults to {@link Instant#now()} if {@code null}
     */
    public void setLastSeen(Instant lastSeen) {
        this.lastSeen = lastSeen != null ? lastSeen : Instant.now();
    }

    /**
     * Compares this device to another object using both IP and MAC addresses.
     *
     * @param o the object to compare against
     * @return {@code true} if {@code o} is a {@code Device} with matching IP and MAC addresses
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Device device)) return false;
        return ipAddress.equals(device.ipAddress) && macAddress.equals(device.macAddress);
    }

    /**
     * Returns a hash code computed from the device's IP and MAC addresses.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(ipAddress, macAddress);
    }

    /**
     * Returns a debug-friendly string representation containing all device fields.
     *
     * @return formatted device details
     */
    @Override
    public String toString() {
        return "Device{" +
                "ipAddress=" + ipAddress +
                ", macAddress=" + macAddress +
                ", hostname='" + hostname + '\'' +
                ", status=" + status +
                ", lastSeen=" + lastSeen +
                '}';
    }
}
