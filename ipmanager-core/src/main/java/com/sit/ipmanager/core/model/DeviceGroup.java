
package com.sit.ipmanager.core.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a group of network devices that are managed together.
 *
 * <p>For example, devices such as lab computers, faculty laptops, or IoT
 * devices can be placed in the same group. This makes it easier for the
 * application to apply the same DNS filtering rules and schedules to multiple
 * devices without managing each device separately.
 *
 * <p>The group stores the MAC addresses of its member devices in a
 * {@link LinkedHashSet}. This prevents the same device from being added more
 * than once and keeps the devices in the order they were added.
 *
 * <p>Methods that access or modify the group members are synchronized to
 * prevent problems when multiple threads use the group at the same time.
 */
public class DeviceGroup {

    private final String id;
    private final String name;
    private final String description;
    private final Set<MacAddress> memberMacs = new LinkedHashSet<>();

    /**
     * Creates a new device group with the given ID, name, and description.
     *
     * <p>A new group starts with no devices as members. Both the group ID and
     * name are required and cannot be {@code null}. The name and description
     * are trimmed to remove unnecessary spaces at the beginning and end.
     * If the description is {@code null}, an empty string is used instead.
     *
     * @param id          the unique identifier used to distinguish this group
     *                    from other device groups; cannot be {@code null}
     * @param name        the name displayed when referring to this group;
     *                    cannot be {@code null}
     * @param description a short explanation of what the group is used for;
     *                    defaults to an empty string if {@code null}
     * @throws NullPointerException if either {@code id} or {@code name} is
     *                               {@code null}
     */
    public DeviceGroup(String id, String name, String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null").trim();
        this.description = description != null ? description.trim() : "";
    }

    /**
     * Returns the unique ID of this device group.
     *
     * <p>The ID can be used to identify this group when working with other
     * parts of the application.
     *
     * @return the unique identifier of the group
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of this device group.
     *
     * <p>The name is returned without any extra spaces at the beginning or
     * end because it is trimmed when the group is created.
     *
     * @return the display name of the group
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the description of this device group.
     *
     * <p>The description explains the purpose of the group. If no description
     * was provided when the group was created, this method returns an empty
     * string.
     *
     * @return the group's description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Adds a device to this group using its MAC address.
     *
     * <p>Each device can only appear once in the group. If the given MAC
     * address is already present, the group remains unchanged and the method
     * returns {@code false}.
     *
     * @param macAddress the MAC address of the device to add; cannot be
     *                   {@code null}
     * @return {@code true} if the device was successfully added, or
     *         {@code false} if it was already a member
     * @throws NullPointerException if {@code macAddress} is {@code null}
     */
    public synchronized boolean addMember(MacAddress macAddress) {
        Objects.requireNonNull(macAddress, "macAddress must not be null");
        return memberMacs.add(macAddress);
    }

    /**
     * Removes a device from this group using its MAC address.
     *
     * <p>If the device is currently a member, its MAC address is removed from
     * the group. If it is not found, the group remains unchanged.
     *
     * <p>This method also accepts {@code null}. In that case, it returns
     * {@code false} without making any changes.
     *
     * @param macAddress the MAC address of the device to remove; may be
     *                   {@code null}
     * @return {@code true} if the device was found and removed, or
     *         {@code false} if it was not a member or {@code null} was passed
     */
    public synchronized boolean removeMember(MacAddress macAddress) {
        return macAddress != null && memberMacs.remove(macAddress);
    }

    /**
     * Checks whether a device belongs to this group.
     *
     * <p>The method searches for the given MAC address in the group's member
     * list. It does not change the group or its members.
     *
     * <p>If {@code null} is passed, the method safely returns {@code false}.
     *
     * @param macAddress the MAC address of the device to check; may be
     *                   {@code null}
     * @return {@code true} if the device is a member of this group, or
     *         {@code false} if it is not found or {@code null} was passed
     */
    public synchronized boolean contains(MacAddress macAddress) {
        return macAddress != null && memberMacs.contains(macAddress);
    }

    /**
     * Returns all MAC addresses of the devices currently in this group.
     *
     * <p>The returned set is a separate copy of the group's members, so
     * changes made to the group later will not affect this result. The set
     * cannot be modified by the caller, which prevents outside code from
     * accidentally changing the group's membership.
     *
     * <p>The original order in which devices were added is also preserved.
     *
     * @return an unmodifiable copy of the MAC addresses of all group members,
     *         in the order they were added
     */
    public synchronized Set<MacAddress> getMemberMacs() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(memberMacs));
    }
}
