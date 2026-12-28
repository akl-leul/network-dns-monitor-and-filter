package com.sit.ipmanager.core.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a named group of network devices—such as lab workstations,
 * faculty laptops, or IoT devices—so the application can apply DNS filtering
 * policies and schedules to a set of devices all at once.
 *
 * <p>The group keeps its member MAC addresses in the exact order they were
 * added by using a {@link LinkedHashSet}. All methods that read or change the
 * member list are synchronized so that multiple threads using the group at the
 * same time cannot corrupt the data or see a broken state.
 */
public class DeviceGroup {

    private final String id;
    private final String name;
    private final String description;
    private final Set<MacAddress> memberMacs = new LinkedHashSet<>();

    /**
     * Creates a new, empty device group using the details provided.
     *
     * <p>The group ID and display name are required and cannot be {@code null}.
     * Any extra spaces at the start or end of the name and description are
     * removed automatically. If no description is provided ({@code null}), an
     * empty string is saved instead.
     *
     * @param id          the unique identifier for this device group; cannot be
     *                    {@code null}
     * @param name        the human-readable display name for this group;
     *                    trimmed before saving and cannot be {@code null}
     * @param description an optional short summary explaining what this group
     *                    is for; trimmed before saving and defaults to an empty
     *                    string if {@code null}
     * @throws NullPointerException if either {@code id} or {@code name} is
     *                              {@code null}
     */
    public DeviceGroup(String id, String name, String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null").trim();
        this.description = description != null ? description.trim() : "";
    }

    /**
     * Gets the unique identifier assigned to this device group.
     *
     * @return the group's unique ID
     */
    public String getId() {
        return id;
    }

    /**
     * Gets the display name of this device group, with any leading or trailing
     * spaces already removed.
     *
     * @return the group's display name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the description explaining the purpose of this device group, with
     * any leading or trailing spaces already removed.
     *
     * @return the group's description, or an empty string if none was given
     */
    public String getDescription() {
        return description;
    }

    /**
     * Adds a device's MAC address to this group.
     *
     * <p>If the device is already in the group, the membership list stays the
     * same and the method returns {@code false}.
     *
     * @param macAddress the hardware MAC address of the device to add; cannot
     *                   be {@code null}
     * @return {@code true} if the device was added for the first time, or
     *         {@code false} if it was already a member
     * @throws NullPointerException if {@code macAddress} is {@code null}
     */
    public synchronized boolean addMember(MacAddress macAddress) {
        Objects.requireNonNull(macAddress, "macAddress must not be null");
        return memberMacs.add(macAddress);
    }

    /**
     * Removes a device's MAC address from this group if it is currently a
     * member.
     *
     * <p>Passing {@code null} is safe and simply returns {@code false} without
     * throwing an error.
     *
     * @param macAddress the hardware MAC address of the device to remove; may
     *                   be {@code null}
     * @return {@code true} if the device was in the group and has been removed,
     *         or {@code false} if it was not found or {@code null} was passed
     */
    public synchronized boolean removeMember(MacAddress macAddress) {
        return macAddress != null && memberMacs.remove(macAddress);
    }

    /**
     * Checks whether a device's MAC address is currently part of this group.
     *
     * <p>Passing {@code null} is safe and simply returns {@code false} without
     * throwing an error.
     *
     * @param macAddress the hardware MAC address to look for; may be
     *                   {@code null}
     * @return {@code true} if the device belongs to this group, or
     *         {@code false} if it does not or {@code null} was passed
     */
    public synchronized boolean contains(MacAddress macAddress) {
        return macAddress != null && memberMacs.contains(macAddress);
    }

    /**
     * Returns a read-only copy of all MAC addresses currently in this group,
     * keeping the order in which they were added.
     *
     * <p>Because this method returns a snapshot copy, later changes to the
     * group will not affect the returned set, and callers cannot accidentally
     * modify the group through it.
     *
     * @return an unmodifiable copy of the set of member MAC addresses
     */
    public synchronized Set<MacAddress> getMemberMacs() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(memberMacs));
    }
}
