
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents an IP address allocation managed by the network's address pool.
 *
 * <p>An allocation connects an IPv4 address to a device's MAC address and
 * optional hostname. It also records the allocation's current state and the
 * time the allocation was created.
 *
 * <p>The MAC address can be {@code null} when the IP address has not been
 * assigned to a specific device. A missing hostname is stored as an empty
 * string. If no state or timestamp is provided, the allocation defaults to
 * {@link AllocationState#ALLOCATED} and the current time.
 *
 * <p>Two allocation objects are considered equal when they contain the same
 * IP address. Their MAC addresses, hostnames, states, and timestamps do not
 * affect equality or hash codes. This allows an address pool to identify an
 * allocation by its IP address even when its other details change.
 */
public class IpAllocation {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private AllocationState state;
    private final Instant allocatedAt;

    /**
     * Creates an IP allocation using the supplied address, device information,
     * allocation state, and timestamp.
     *
     * <p>The IP address is required and cannot be {@code null}. The MAC address
     * may be {@code null} if no device is currently associated with the
     * allocation. The hostname is trimmed before it is stored, and a
     * {@code null} hostname is replaced with an empty string.
     *
     * <p>If the state is {@code null}, it defaults to
     * {@link AllocationState#ALLOCATED}. If the timestamp is {@code null},
     * the current time is used.
     *
     * @param ipAddress IPv4 address assigned to this allocation; must not be {@code null}
     * @param macAddress MAC address of the associated device, or {@code null} if no device is assigned
     * @param hostname optional hostname for the device; leading and trailing whitespace is removed, and {@code null} becomes an empty string
     * @param state current allocation state; defaults to {@link AllocationState#ALLOCATED} if {@code null}
     * @param allocatedAt time when the allocation was recorded; defaults to the current time if {@code null}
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
     * Creates an allocation in the {@link AllocationState#ALLOCATED} state
     * and records the current time as its allocation timestamp.
     *
     * <p>The supplied IP address is required. The MAC address may be
     * {@code null}, and the hostname is trimmed before being stored. If the
     * hostname is {@code null}, an empty string is stored instead.
     *
     * @param ipAddress IPv4 address assigned to this allocation; must not be {@code null}
     * @param macAddress MAC address of the associated device, or {@code null} if no device is assigned
     * @param hostname optional hostname for the device; leading and trailing whitespace is removed, and {@code null} becomes an empty string
     * @throws NullPointerException if {@code ipAddress} is {@code null}
     */
    public IpAllocation(IPAddress ipAddress, MacAddress macAddress, String hostname) {
        this(ipAddress, macAddress, hostname, AllocationState.ALLOCATED, Instant.now());
    }

    /**
     * Returns the IP address assigned to this allocation.
     *
     * @return the allocated {@link IPAddress}
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }

    /**
     * Returns the MAC address of the device associated with this allocation.
     *
     * <p>This value is {@code null} when no MAC address has been assigned.
     *
     * @return the associated {@link MacAddress}, or {@code null} if unassigned
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Returns the hostname stored for this allocation.
     *
     * <p>The hostname is trimmed when the object is created. If no hostname
     * was provided, this method returns an empty string rather than
     * {@code null}.
     *
     * @return the trimmed hostname, or an empty string if none was provided
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * Returns the current state of this allocation.
     *
     * <p>The state describes the allocation's current position in the
     * address pool's lifecycle. It can be changed using {@link #setState(AllocationState)}.
     *
     * @return the current {@link AllocationState}
     */
    public AllocationState getState() {
        return state;
    }

    /**
     * Changes the current state of this allocation.
     *
     * <p>The new state must not be {@code null}. The updated state is returned
     * by subsequent calls to {@link #getState()}.
     *
     * @param state the new allocation state; must not be {@code null}
     * @throws NullPointerException if {@code state} is {@code null}
     */
    public void setState(AllocationState state) {
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    /**
     * Returns the time when this allocation was recorded.
     *
     * <p>This timestamp is set when the allocation is created and cannot be
     * changed through this class.
     *
     * @return the allocation creation timestamp
     */
    public Instant getAllocatedAt() {
        return allocatedAt;
    }

    /**
     * Checks whether this allocation is equal to another object.
     *
     * <p>Two allocations are considered equal if they have the same IP
     * address. Their MAC addresses, hostnames, states, and allocation
     * timestamps are not considered during the comparison.
     *
     * @param o the object to compare with this allocation
     * @return {@code true} if the other object is an {@code IpAllocation}
     *         with the same IP address; {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IpAllocation that)) return false;
        return ipAddress.equals(that.ipAddress);
    }

    /**
     * Calculates a hash code using this allocation's IP address.
     *
     * <p>Allocations with the same IP address produce the same hash code,
     * matching the equality behavior defined in {@link #equals(Object)}.
     *
     * @return the hash code derived from the IP address
     */
    @Override
    public int hashCode() {
        return ipAddress.hashCode();
    }

    /**
     * Returns a short text description of this allocation.
     *
     * <p>The description contains the IP address, the associated MAC address
     * (or {@code unassigned} when no MAC address is available), and the
     * current allocation state.
     *
     * @return a formatted string showing the IP address, MAC address, and state
     */
    @Override
    public String toString() {
        return ipAddress + " -> " + (macAddress != null ? macAddress : "unassigned") + " [" + state + "]";
    }
}
