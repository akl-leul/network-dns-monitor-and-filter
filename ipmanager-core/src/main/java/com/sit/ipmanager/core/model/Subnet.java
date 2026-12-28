package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.CidrUtils;
import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Represents an IPv4 subnet managed by the application and defined in CIDR
 * notation (such as {@code 192.168.10.0/24}).
 *
 * <p>When a subnet is created, its name and CIDR notation are validated, and
 * {@link CidrUtils} is used to calculate and store its network address,
 * broadcast address, and usable host count.
 *
 * <p>Two {@code Subnet} objects are treated as equal whenever they share the
 * same CIDR string, regardless of their names. This lets the application detect
 * and treat subnets covering the exact same address range as duplicates.
 */
public class Subnet {

    private final String name;
    private final String cidr;
    private final IPAddress networkAddress;
    private final IPAddress broadcastAddress;
    private final long totalHosts;

    /**
     * Creates a new subnet using the given name and CIDR block.
     *
     * <p>The name must not be blank, and the CIDR string cannot be
     * {@code null}. From that CIDR block, the constructor calculates and saves
     * the subnet's network address, broadcast address, and number of usable
     * host addresses.
     *
     * @param name a readable name that identifies this subnet; cannot be blank
     * @param cidr the CIDR notation defining this IPv4 subnet range; cannot be
     *             {@code null}
     * @throws NullPointerException     if {@code cidr} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank or {@code cidr}
     *                                  is not a valid CIDR block
     */
    public Subnet(String name, String cidr) {
        this.name = Validators.requireNonBlank(name, "Subnet name");
        this.cidr = Objects.requireNonNull(cidr, "CIDR must not be null");
        this.networkAddress = CidrUtils.networkAddress(cidr);
        this.broadcastAddress = CidrUtils.broadcastAddress(cidr);
        this.totalHosts = CidrUtils.usableHostCount(cidr);
    }

    /**
     * Gets the validated name assigned to this subnet.
     *
     * @return the subnet's name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the CIDR notation that defines this subnet's address range.
     *
     * @return the CIDR string
     */
    public String getCidr() {
        return cidr;
    }

    /**
     * Gets the network address marking the very start of this subnet's IPv4
     * address range.
     *
     * @return the subnet's network {@link IPAddress}
     */
    public IPAddress getNetworkAddress() {
        return networkAddress;
    }

    /**
     * Gets the broadcast address marking the end of this subnet's IPv4 address
     * range.
     *
     * @return the subnet's broadcast {@link IPAddress}
     */
    public IPAddress getBroadcastAddress() {
        return broadcastAddress;
    }

    /**
     * Gets the number of usable host IP addresses available in this subnet, as
     * calculated from its CIDR block.
     *
     * @return the usable host count
     */
    public long getTotalHosts() {
        return totalHosts;
    }

    /**
     * Checks whether the given IP address falls inside this subnet's CIDR
     * range.
     *
     * @param ip the IP address to check
     * @return {@code true} if {@code ip} belongs to this subnet, or
     *         {@code false} otherwise
     */
    public boolean contains(IPAddress ip) {
        return CidrUtils.contains(cidr, ip);
    }

    /**
     * Checks whether another object represents the same subnet as this one.
     *
     * <p>Equality is based only on the CIDR string. Two subnets with the same
     * CIDR are considered equal even if their names are different.
     *
     * @param o the object to compare against this subnet
     * @return {@code true} if {@code o} is a {@code Subnet} with the same CIDR
     *         string, or {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subnet subnet)) return false;
        return cidr.equals(subnet.cidr);
    }

    /**
     * Generates a hash code based only on this subnet's CIDR string.
     *
     * <p>Subnets with the same CIDR produce the same hash code, matching
     * {@link #equals(Object)}.
     *
     * @return the hash code calculated from the CIDR string
     */
    @Override
    public int hashCode() {
        return Objects.hash(cidr);
    }

    /**
     * Builds a short, readable label showing the subnet's name followed by its
     * CIDR block in parentheses.
     *
     * @return a formatted string such as {@code "Office LAN (192.168.10.0/24)"}
     */
    @Override
    public String toString() {
        return name + " (" + cidr + ")";
    }
}
