package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents the assignment of an IP address to a host, MAC address, or pool
 * reservation.
 *
 * <p>Equality and hashing are based solely on {@code ipAddress} so an address
 * pool can track one allocation record per IP even as its lease state or bound
 * device changes.
 */
public class IpAllocation {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private AllocationState state;
    private final Instant allocatedAt;

    /**
     * Creates an IP allocation record with explicit state and timestamp metadata.
     *
     * @param ipAddress assigned IPv4 address; must not be {@code null}
     * @param macAddress bound hardware MAC address, or {@code null} if unassigned
     * @param hostname optional host label; trimmed and defaults to an empty string if {@code null}
     * @param state pool lifecycle state; defaults to {@link AllocationState#ALLOCATED} if {@code null}
     * @param allocatedAt timestamp when the allocation was recorded; defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if {@code ipAddress} is {@code null}
     */
    public IpAllocation(IPAddress ipAddress, MacAddress macAddress, String hostname, AllocationState state, Instant allocatedAt) {
        this.ipAddress = Objects.requireNonNull(ipAddress, "ipAddress must not be null");
        this.macAddress = macAddress;
        this.hostname = hostname != null ? hostname.trim() : "";
        this.state = state != null ? state : AllocationState.ALLOCATED;
        this.allocatedAt = allocatedAt != null ? allocatedAt : Instant.now();
    }

    /**
     * Creates an active {@link AllocationState#ALLOCATED} record with the current
     * timestamp.
     *
     * @param ipAddress assigned IPv4 address; must not be {@code null}
     * @param macAddress bound hardware MAC address, or {@code null} if unassigned
     * @param hostname optional host label; trimmed and defaults to an empty string if {@code null}
     * @throws NullPointerException if {@code ipAddress} is {@code null}
     */
    public IpAllocation(IPAddress ipAddress, MacAddress macAddress, String hostname) {
        this(ipAddress, macAddress, hostname, AllocationState.ALLOCATED, Instant.now());
    }

    /**
     * Returns the IPv4 address covered by this allocation.
     *
     * @return the allocated {@link IPAddress}
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }

    /**
     * Returns the MAC address bound to this IP allocation, if any.
     *
     * @return the bound {@link MacAddress}, or {@code null} if unassigned
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Returns the trimmed hostname associated with this allocation.
     *
     * @return the hostname, or an empty string if none was provided
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * Returns the current lifecycle state of this allocation.
     *
     * @return the current {@link AllocationState}
     */
    public AllocationState getState() {
        return state;
    }

    /**
     * Updates the lifecycle state of this allocation.
     *
     * @param state new allocation state; must not be {@code null}
     * @throws NullPointerException if {@code state} is {@code null}
     */
    public void setState(AllocationState state) {
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    /**
     * Returns the timestamp when this allocation was recorded.
     *
     * @return the allocation time
     */
    public Instant getAllocatedAt() {
        return allocatedAt;
    }

    /**
     * Compares this allocation to another object by {@code ipAddress}.
     *
     * @param o the object to compare against
     * @return {@code true} if {@code o} is an {@code IpAllocation} for the same IP address
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IpAllocation that)) return false;
        return ipAddress.equals(that.ipAddress);
    }

    /**
     * Returns a hash code derived from {@code ipAddress}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return ipAddress.hashCode();
    }

    /**
     * Formats the allocation as a concise summary showing IP, MAC binding (or
     * {@code unassigned}), and state.
     *
     * @return formatted allocation string
     */
    @Override
    public String toString() {
        return ipAddress + " -> " + (macAddress != null ? macAddress : "unassigned") + " [" + state + "]";
    }
}
