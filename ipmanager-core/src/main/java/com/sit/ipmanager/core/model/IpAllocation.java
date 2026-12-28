package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Keeps track of an IPv4 address allocation inside the network's managed
 * address pool.
 *
 * <p>Each allocation links an IPv4 address to a device's MAC address and an
 * optional hostname, while also tracking what state the allocation is in and
 * when it was recorded.
 *
 * <p>If no device is tied to the address yet, the MAC address can be left as
 * {@code null}. A missing hostname is saved as an empty string rather than
 * {@code null}. When no state or timestamp is provided, the allocation
 * automatically starts in {@link AllocationState#ALLOCATED} using the current
 * date and time.
 *
 * <p>Two {@code IpAllocation} objects are treated as equal whenever they share
 * the same IP address. Other details—such as the MAC address, hostname,
 * state, and timestamp—are ignored for equality and hash codes so the address
 * pool can always look up an allocation by its IP address even after its other
 * fields change.
 */
public class IpAllocation {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;
    private final String hostname;
    private AllocationState state;
    private final Instant allocatedAt;

    /**
     * Creates a new IP address allocation with the given address, device
     * details, state, and timestamp.
     *
     * <p>The IP address is required and cannot be {@code null}. The MAC address
     * is optional and may be {@code null} when the address is not currently
     * assigned to a device. Any extra spaces at the start or end of the
     * hostname are trimmed off, and passing {@code null} stores an empty string
     * instead.
     *
     * <p>If no state is given ({@code null}), it defaults to
     * {@link AllocationState#ALLOCATED}. If no timestamp is given
     * ({@code null}), the current date and time are recorded automatically.
     *
     * @param ipAddress   the IPv4 address assigned to this allocation; cannot
     *                    be {@code null}
     * @param macAddress  the hardware MAC address of the device using this
     *                    address, or {@code null} if unassigned
     * @param hostname    an optional readable name for the device; trimmed
     *                    before saving, and {@code null} becomes an empty
     *                    string
     * @param state       the starting state of this allocation; defaults to
     *                    {@link AllocationState#ALLOCATED} if {@code null}
     * @param allocatedAt the date and time when this allocation was recorded;
     *                    defaults to the current time if {@code null}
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
     * Creates a new IP address allocation that starts in the
     * {@link AllocationState#ALLOCATED} state using the current date and time.
     *
     * <p>The IP address is required and cannot be {@code null}. The MAC address
     * may be {@code null} if no device is assigned yet. Extra spaces at the
     * beginning or end of the hostname are trimmed off, and passing
     * {@code null} stores an empty string instead.
     *
     * @param ipAddress  the IPv4 address assigned to this allocation; cannot be
     *                   {@code null}
     * @param macAddress the hardware MAC address of the device using this
     *                   address, or {@code null} if unassigned
     * @param hostname   an optional readable name for the device; trimmed
     *                   before saving, and {@code null} becomes an empty string
     * @throws NullPointerException if {@code ipAddress} is {@code null}
     */
    public IpAllocation(IPAddress ipAddress, MacAddress macAddress, String hostname) {
        this(ipAddress, macAddress, hostname, AllocationState.ALLOCATED, Instant.now());
    }

    /**
     * Gets the IPv4 address belonging to this allocation.
     *
     * @return the allocated {@link IPAddress}
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }

    /**
     * Gets the hardware MAC address of the device currently tied to this
     * allocation.
     *
     * <p>Returns {@code null} if no device is assigned to this IP address yet.
     *
     * @return the device's {@link MacAddress}, or {@code null} if unassigned
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Gets the hostname saved for this allocation, with any leading or trailing
     * spaces already removed.
     *
     * <p>If no hostname was provided when the allocation was created, this
     * returns an empty string instead of {@code null}.
     *
     * @return the trimmed hostname, or an empty string if none was given
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * Gets the current state of this allocation within the address pool's
     * lifecycle.
     *
     * <p>You can update this state later using
     * {@link #setState(AllocationState)}.
     *
     * @return the current {@link AllocationState}
     */
    public AllocationState getState() {
        return state;
    }

    /**
     * Updates the current state of this allocation.
     *
     * <p>The new state cannot be {@code null}. Future calls to
     * {@link #getState()} will return the value set here.
     *
     * @param state the new allocation state; cannot be {@code null}
     * @throws NullPointerException if {@code state} is {@code null}
     */
    public void setState(AllocationState state) {
        this.state = Objects.requireNonNull(state, "state must not be null");
    }

    /**
     * Gets the date and time when this allocation was originally recorded.
     *
     * <p>This value is fixed when the object is created and cannot be modified
     * later.
     *
     * @return the timestamp when the allocation was created
     */
    public Instant getAllocatedAt() {
        return allocatedAt;
    }

    /**
     * Checks whether another object represents the same IP allocation as this
     * one.
     *
     * <p>Equality is based strictly on the IP address. Two allocations with the
     * same IP address are considered equal even if their MAC addresses,
     * hostnames, states, or timestamps are different.
     *
     * @param o the object to compare against this allocation
     * @return {@code true} if {@code o} is an {@code IpAllocation} with the
     *         same IP address, or {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof IpAllocation that)) return false;
        return ipAddress.equals(that.ipAddress);
    }

    /**
     * Generates a hash code based only on this allocation's IP address.
     *
     * <p
