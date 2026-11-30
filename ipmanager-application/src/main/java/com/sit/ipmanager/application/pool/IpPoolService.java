package com.sit.ipmanager.application.pool;

import com.sit.ipmanager.core.model.AllocationState;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.IpAllocation;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages subnet IP address pools, tracking allocations and preventing IP exhaustion.
 */
public class IpPoolService {

    private final Subnet subnet;
    private final Map<IPAddress, IpAllocation> allocations = new ConcurrentHashMap<>();

    public IpPoolService(Subnet subnet) {
        this.subnet = Objects.requireNonNull(subnet, "Subnet must not be null");
    }

    public synchronized Optional<IpAllocation> allocate(MacAddress mac, String hostname) {
        for (IpAllocation alloc : allocations.values()) {
            if (mac.equals(alloc.getMacAddress()) && alloc.getState() == AllocationState.ALLOCATED) {
                return Optional.of(alloc);
            }
        }

        IPAddress current = subnet.getNetworkAddress().next();
        IPAddress broadcast = subnet.getBroadcastAddress();

        while (current.compareTo(broadcast) < 0) {
            if (!allocations.containsKey(current)) {
                IpAllocation allocation = new IpAllocation(current, mac, hostname, AllocationState.ALLOCATED, Instant.now());
                allocations.put(current, allocation);
                return Optional.of(allocation);
            }
            current = current.next();
        }
        return Optional.empty();
    }

    public synchronized boolean release(IPAddress ip) {
        return allocations.remove(ip) != null;
    }

    public synchronized void reserve(IPAddress ip, String reason) {
        if (!subnet.contains(ip)) {
            throw new IllegalArgumentException("IP " + ip + " is not in subnet " + subnet.getCidr());
        }
        allocations.put(ip, new IpAllocation(ip, null, reason, AllocationState.RESERVED, Instant.now()));
    }

    public List<IpAllocation> getAllocations() {
        return new ArrayList<>(allocations.values());
    }

    public long getAvailableCount() {
        return Math.max(0, subnet.getTotalHosts() - allocations.size());
    }

    public Subnet getSubnet() {
        return subnet;
    }
}
