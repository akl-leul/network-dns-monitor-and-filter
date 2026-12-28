package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.CidrUtils;
import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/**
 * Represents a managed IPv4 subnet defined by a CIDR block (such as
 * {@code 192.168.10.0/24}).
 *
 * <p>Validates and derives the network address, broadcast address, and usable
 * host count at construction time using {@link CidrUtils}. Equality and hashing
 * are based on the CIDR string so subnets can be deduplicated by range.
 */
public class Subnet {

    private final String name;
    private final String cidr;
    private final IPAddress networkAddress;
    private final IPAddress broadcastAddress;
    private final long totalHosts;

    /**
     * Creates a subnet after validating its name and CIDR notation and computing
     * its addressing bounds.
     *
     * @param name human-readable label for the subnet; must be non-blank
     * @param cidr CIDR block notation describing the IPv4 range; must not be {@code null}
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
     * Returns the validated name of this subnet.
     *
     * @return the subnet name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the CIDR block string defining this subnet.
     *
     * @return the CIDR string
     */
    public String getCidr() {
        return cidr;
    }

    /**
     * Returns the network (base) IPv4 address for this subnet.
     *
     * @return the network {@link IPAddress}
     */
    public IPAddress getNetworkAddress() {
        return networkAddress;
    }

    /**
     * Returns the broadcast IPv4 address for this subnet.
     *
     * @return the broadcast {@link IPAddress}
     */
    public IPAddress getBroadcastAddress() {
        return broadcastAddress;
    }

    /**
     * Returns the number of usable host addresses in this subnet.
     *
     * @return usable host count
     */
    public long getTotalHosts() {
        return totalHosts;
    }

    /**
     * Checks whether the given IPv4 address falls inside this subnet's CIDR block.
     *
     * @param ip address to check
     * @return {@code true} if {@code ip} belongs to this subnet, {@code false} otherwise
     */
    public boolean contains(IPAddress ip) {
        return CidrUtils.contains(cidr, ip);
    }

    /**
     * Compares this subnet to another object by its CIDR string.
     *
     * @param o the object to compare against
     * @return {@code true} if {@code o} is a {@code Subnet} with the same CIDR
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subnet subnet)) return false;
        return cidr.equals(subnet.cidr);
    }

    /**
     * Returns a hash code derived from this subnet's CIDR string.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(cidr);
    }

    /**
     * Returns a concise label combining the subnet name and CIDR block.
     *
     * @return formatted subnet string
     */
    @Override
    public String toString() {
        return name + " (" + cidr + ")";
    }
}
