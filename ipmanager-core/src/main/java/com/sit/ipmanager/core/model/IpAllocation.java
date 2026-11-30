package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Represents the assignment of an IP address to a host or reservation. */
public class IpAllocation {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private AllocationState state;
    private final Instant allocatedAt;

    public IpAllocation(IPAddress ipAddress, MacAddress macAddress, String hostname, AllocationState state, Instant allocatedAt) {
        this.ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        this.macAddress = macAddress;
        this.hostname = hostname != null ? hostname.trim() : "";
        this.state = state != null ? state : AllocationState.ALLOCATED;
        this.allocatedAt = allocatedAt != null ? allocatedAt : Instant.now();
    }

    public IpAllocation(IPAddress ipAddress, MacAddress macAddress, String hostname) {
        this(ipAddress, macAddress, hostname, AllocationState.ALLOCATED, Instant.now());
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

    public AllocationState getState() {
        return state;
    }

    public void setState(AllocationState state) {
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    public Instant getAllocatedAt() {
        return allocatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IpAllocation that)) return false;
        return ipAddress.equals(that.ipAddress);
    }

    @Override
    public int hashCode() {
        return ipAddress.hashCode();
    }

    @Override
    public String toString() {
        return ipAddress + " -> " + (macAddress != null ? macAddress : "unassigned") + " [" + state + "]";
    }
}
