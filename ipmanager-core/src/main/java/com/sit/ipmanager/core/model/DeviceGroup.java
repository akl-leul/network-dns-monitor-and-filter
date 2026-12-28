package com.sit.ipmanager.core.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Logical grouping of network devices (such as lab workstations, faculty laptops,
 * or IoT hosts) used to scope DNS filtering policies and schedules.
 *
 * <p>Membership is stored in insertion order using a {@link LinkedHashSet} and
 * guarded with synchronized methods so concurrent readers and writers cannot
 * corrupt the member collection.
 */
public class DeviceGroup {

    private final String id;
    private final String name;
    private final String description;
    private final Set<MacAddress> memberMacs = new LinkedHashSet<>();

    /**
     * Creates a new device group with an empty member set.
     *
     * @param id unique identifier for this group; must not be {@code null}
     * @param name display name for the group; trimmed and must not be {@code null}
     * @param description optional summary of the group's purpose; trimmed and defaults to an empty string if {@code null}
     * @throws NullPointerException if {@code id} or {@code name} is {@code null}
     */
    public DeviceGroup(String id, String name, String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null").trim();
        this.description = description != null ? description.trim() : "";
    }

    /**
     * Returns the unique identifier for this device group.
     *
     * @return the group ID
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the trimmed display name of this device group.
     *
     * @return the group name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the trimmed description of this device group.
     *
     * @return the group description, or an empty string if none was provided
     */
    public String getDescription() {
        return description;
    }

    /**
     * Adds a device MAC address to this group.
     *
     * @param macAddress hardware address to include; must not be {@code null}
     * @return {@code true} if the address was newly added, {@code false} if it was already a member
     * @throws NullPointerException if {@code macAddress} is {@code null}
     */
    public synchronized boolean addMember(MacAddress macAddress) {
        Objects.requireNonNull(macAddress, "macAddress must not be null");
        return memberMacs.add(macAddress);
    }

    /**
     * Removes a device MAC address from this group if present.
     *
     * @param macAddress hardware address to remove; safe to pass {@code null}
     * @return {@code true} if the address was present and removed, {@code false} otherwise
     */
    public synchronized boolean removeMember(MacAddress macAddress) {
        return macAddress != null && memberMacs.remove(macAddress);
    }

    /**
     * Checks whether a device MAC address currently belongs to this group.
     *
     * @param macAddress hardware address to check; safe to pass {@code null}
     * @return {@code true} if the address is in the group, {@code false} otherwise
     */
    public synchronized boolean contains(MacAddress macAddress) {
        return macAddress != null && memberMacs.contains(macAddress);
    }

    /**
     * Returns an unmodifiable snapshot of the MAC addresses currently in this group,
     * preserving insertion order.
     *
     * @return unmodifiable set of member MAC addresses
     */
    public synchronized Set<MacAddress> getMemberMacs() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(memberMacs));
    }
}
