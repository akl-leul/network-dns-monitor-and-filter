package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Represents a network host tracked by the monitor. */
public class Device {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private DeviceStatus status;
    private Instant lastSeen;

    public Device(IPAddress ipAddress, MacAddress macAddress, String hostname, DeviceStatus status, Instant lastSeen) {
        this.ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        this.macAddress = Objects.requireNonNull(macAddress, "macAddress must not be null");
        this.hostname = hostname != null ? hostname.trim() : "";
        this.status = status != null ? status : DeviceStatus.UNKNOWN;
        this.lastSeen = lastSeen != null ? lastSeen : Instant.now();
    }

    public Device(IPAddress ipAddress, MacAddress macAddress, String hostname) {
        this(ipAddress, macAddress, hostname, DeviceStatus.ONLINE, Instant.now());
    }

    public IPAddress getIpAddress() {
        return ipAddress;
    }

    public MacAddress getMacAddress() {
        return macAddress;
    }

    public String getHostname() {
        return hostname;
    }

    public DeviceStatus getStatus() {
        return status;
    }

    public void setStatus(DeviceStatus status) {
        this.status = status != null ? status : DeviceStatus.UNKNOWN;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public void setLastSeen(Instant lastSeen) {
        this.lastSeen = lastSeen != null ? lastSeen : Instant.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Device device)) return false;
        return ipAddress.equals(device.ipAddress) && macAddress.equals(device.macAddress);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ipAddress, macAddress);
    }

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
