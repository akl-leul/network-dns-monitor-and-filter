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
 * Manages the allocation of IP addresses within a specific network subnet.
 *
 * <p>This service keeps track of which IP addresses have been assigned to
 * devices and which addresses have been reserved for other purposes. It
 * helps prevent the same address from being assigned to multiple devices
 * and allows unused addresses to be released back into the pool.
 *
 * <p>It also provides information about existing allocations and the number
 * of addresses that are still available in the subnet.
 */
public class IpPoolService {

    private final Subnet subnet;
    private final Map<IPAddress, IpAllocation> allocations = new ConcurrentHashMap<>();

    /**
     * Creates an IP address pool for the specified subnet.
     *
     * <p>All address allocation and reservation operations performed by this
     * service will be limited to the supplied subnet.
     *
     * @param subnet the subnet whose IP addresses will be managed
     * @throws NullPointerException if the subnet is null
     */
    public IpPoolService(Subnet subnet) {
        this.subnet = Objects.requireNonNull(subnet, "Subnet must not be null");
    }

    /**
     * Allocates an available IP address to a device.
     *
     * <p>Before assigning a new address, the service checks whether the
     * supplied MAC address already has an allocated IP address. If an
     * allocation exists, it is returned instead of creating another one.
     *
     * <p>Otherwise, the service searches the subnet starting from the first
     * address after the network address and selects the first address that
     * is not already present in the allocation map. The broadcast address
     * itself is not allocated.
     *
     * @param mac the MAC address of the device requesting an IP address
     * @param hostname the hostname or description associated with the allocation
     * @return an {@link Optional} containing the existing or newly created
     *         allocation, or an empty value if no available address is found
     */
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

    /**
     * Releases an IP address by removing its allocation from the pool.
     *
     * <p>Once removed, the address is no longer tracked as allocated or
     * reserved and can be considered available for a future allocation.
     *
     * @param ip the IP address to release
     * @return {@code true} if an allocation existed and was removed,
     *         or {@code false} if the address was not found
     */
    public synchronized boolean release(IPAddress ip) {
        return allocations.remove(ip) != null;
    }

    /**
     * Reserves an IP address for a specific purpose without assigning it
     * to a device.
     *
     * <p>The address must belong to the subnet managed by this service.
     * A reservation is stored with the {@code RESERVED} allocation state,
     * and the supplied reason is saved as its associated description.
     *
     * @param ip the IP address to reserve
     * @param reason the reason or description for reserving the address
     * @throws IllegalArgumentException if the IP address is outside the managed subnet
     */
    public synchronized void reserve(IPAddress ip, String reason) {
        if (!subnet.contains(ip)) {
            throw new IllegalArgumentException("IP " + ip + " is not in subnet " + subnet.getCidr());
        }
        allocations.put(ip, new IpAllocation(ip, null, reason, AllocationState.RESERVED, Instant.now()));
    }

    /**
     * Returns a list containing all current IP address allocations and
     * reservations in the pool.
     *
     * <p>A new list is created, so changes made to the returned list do not
     * directly change the allocation map maintained by this service.
     *
     * @return a list of all currently tracked IP allocations
     */
    public List<IpAllocation> getAllocations() {
        return new ArrayList<>(allocations.values());
    }

    /**
     * Calculates how many IP addresses are currently available in the subnet.
     *
     * <p>The result is calculated by subtracting the number of tracked
     * allocations and reservations from the subnet's total host count.
     * The returned value will never be negative.
     *
     * @return the estimated number of available IP addresses
     */
    public long getAvailableCount() {
        return Math.max(0, subnet.getTotalHosts() - allocations.size());
    }

    /**
     * Returns the subnet managed by this IP pool service.
     *
     * @return the subnet associated with this service
     */
    public Subnet getSubnet() {
        return subnet;
    }
}
