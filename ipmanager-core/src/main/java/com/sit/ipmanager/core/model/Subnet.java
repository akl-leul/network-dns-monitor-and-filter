package com.sit.ipmanager.core.model;

import com.sit.ipmanager.core.util.CidrUtils;
import com.sit.ipmanager.core.util.Validators;
import java.util.Objects;

/** Represents a managed IPv4 subnet defined by a CIDR block. */
public class Subnet {

    private final String name;
    private final String cidr;
    private final IPAddress networkAddress;
    private final IPAddress broadcastAddress;
    private final long totalHosts;

    public Subnet(String name, String cidr) {
        this.name = Validators.requireNonBlank(name, "Subnet name");
        this.cidr = Objects.requireNonNull(cidr, "CIDR must not be null");
        this.networkAddress = CidrUtils.networkAddress(cidr);
        this.broadcastAddress = CidrUtils.broadcastAddress(cidr);
        this.totalHosts = CidrUtils.usableHostCount(cidr);
    }

    public String getName() {
        return name;
    }

    public String getCidr() {
        return cidr;
    }

    public IPAddress getNetworkAddress() {
        return networkAddress;
    }

    public IPAddress getBroadcastAddress() {
        return broadcastAddress;
    }

    public long getTotalHosts() {
        return totalHosts;
    }

    public boolean contains(IPAddress ip) {
        return CidrUtils.contains(cidr, ip);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subnet subnet)) return false;
        return cidr.equals(subnet.cidr);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cidr);
    }

    @Override
    public String toString() {
        return name + " (" + cidr + ")";
    }
}
