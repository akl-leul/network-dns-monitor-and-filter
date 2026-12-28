
package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.CidrUtils;
import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Represents an IPv4 subnet managed by the application and defined using
 * CIDR notation, such as {@code 192.168.10.0/24}.
 *
 * <p>When a subnet is created, its name and CIDR notation are validated.
 * The application also calculates and stores the network address, broadcast
 * address, and number of usable host addresses using {@link CidrUtils}.
 *
 * <p>Two subnet objects are considered equal when they have the same CIDR
 * string, regardless of their names. This allows subnets with the same
 * CIDR value to be treated as duplicates.
 */
public class Subnet {

    private final String name;
    private final String cidr;
    private final IPAddress networkAddress;
    private final IPAddress broadcastAddress;
    private final long totalHosts;

    /**
     * Creates a subnet using the supplied name and CIDR block.
     *
     * <p>The name is validated to ensure it is not blank. The CIDR value
     * must not be {@code null} and is used to calculate the subnet's
     * network address, broadcast address, and usable host count.
     *
     * @param name human-readable name used to identify the subnet; must not be blank
     * @param cidr CIDR notation defining the IPv4 subnet range; must not be {@code null}
     * @throws NullPointerException if {@code cidr} is {@code null}
     * @throws IllegalArgumentException if {@code name} is blank or {@code cidr} is invalid
     */
    public Subnet(String name, String cidr) {
        this.name = Validators.requireNonBlank(name, "Subnet name");
        this.cidr = Objects.requireNonNull(cidr, "CIDR must not be null");
        this.networkAddress = CidrUtils.networkAddress(cidr);
        this.broadcastAddress = CidrUtils.broadcastAddress(cidr);
        this.totalHosts = CidrUtils.usableHostCount(cidr);
    }

    /**
     * Returns the validated name assigned to this subnet.
     *
     * @return the subnet name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the CIDR notation used to define this subnet's address range.
     *
     * @return the CIDR string
     */
    public String getCidr() {
        return cidr;
    }

    /**
     * Returns the network address, which identifies the beginning of this
     * subnet's IPv4 address range.
     *
     * @return the network {@link IPAddress}
     */
    public IPAddress getNetworkAddress() {
        return networkAddress;
    }

    /**
     * Returns the broadcast address associated with this subnet.
     *
     * @return the broadcast {@link IPAddress}
     */
    public IPAddress getBroadcastAddress() {
        return broadcastAddress;
    }

    /**
     * Returns the number of usable host addresses available in this subnet,
     * as calculated from its CIDR block.
     *
     * @return the number of usable host addresses
     */
    public long getTotalHosts() {
        return totalHosts;
    }

    /**
     * Checks whether the given IP address belongs to this subnet's CIDR range.
     *
     * @param ip IP address to check
     * @return {@code true} if {@code ip} belongs to this subnet, or
     *         {@code false} otherwise
     */
    public boolean contains(IPAddress ip) {
        return CidrUtils.contains(cidr, ip);
    }

    /**
     * Checks whether this subnet is equal to another object.
     *
     * <p>Two subnet objects are considered equal when both have the same
     * CIDR string. Their names and other calculated values are not used
     * in the comparison.
     *
     * @param o object to compare with this subnet
     * @return {@code true} if {@code o} is a {@code Subnet} with the same CIDR,
     *         or {@code false} otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subnet subnet)) return false;
        return cidr.equals(subnet.cidr);
    }

    /**
     * Generates a hash code using this subnet's CIDR string.
     *
     * <p>Subnets with the same CIDR value produce the same hash code,
     * consistent with the {@link #equals(Object)} method.
     *
     * @return hash code calculated from the CIDR string
     */
    @Override
    public int hashCode() {
        return Objects.hash(cidr);
    }

    /**
     * Returns a readable string containing the subnet's name and CIDR block.
     *
     * @return subnet name followed by its CIDR string in parentheses
     */
    @Override
    public String toString() {
        return name + " (" + cidr + ")";
    }
}
