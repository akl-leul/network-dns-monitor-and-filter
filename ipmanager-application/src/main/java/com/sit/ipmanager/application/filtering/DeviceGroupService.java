package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.DeviceGroup;
import com.sit.ipmanager.core.model.MacAddress;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages device groups and their membership within the network.
 *
 * <p>This service allows the application to create groups, find existing
 * groups, and assign network devices to them using their MAC addresses.
 * These groups can then be used to apply DNS filtering policies to
 * specific sets of devices instead of applying the same rules to every
 * device on the network.</p>
 *
 * <p>Groups are stored in a concurrent map, allowing the service to handle
 * access from multiple threads safely.</p>
 */
public class DeviceGroupService {

    /**
     * Stores all device groups using their unique IDs as keys.
     */
    private final Map<String, DeviceGroup> groups = new ConcurrentHashMap<>();

    /**
     * Creates a new device group with the provided name and description.
     *
     * <p>A unique ID is automatically generated for the group before it is
     * stored in the service. The group is then returned so it can be used
     * elsewhere in the application.</p>
     *
     * @param name name of the group; must not be null or blank
     * @param description short explanation of the group's purpose
     * @return the newly created device group
     * @throws IllegalArgumentException if the group name is null or blank
     */
    public DeviceGroup createGroup(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Group name must not be blank");
        }
        String id = UUID.randomUUID().toString();
        DeviceGroup group = new DeviceGroup(id, name, description);
        groups.put(id, group);
        return group;
    }

    /**
     * Searches for a device group using its unique ID.
     *
     * <p>If the ID is null or no group with that ID exists, an empty
     * Optional is returned instead of null.</p>
     *
     * @param groupId unique ID of the group to find
     * @return an Optional containing the matching group, or an empty
     *         Optional if no matching group exists
     */
    public Optional<DeviceGroup> findById(String groupId) {
        return groupId == null ? Optional.empty() : Optional.ofNullable(groups.get(groupId));
    }

    /**
     * Adds a device to an existing group using its MAC address.
     *
     * <p>The method first checks whether the requested group exists.
     * If it does, the device's MAC address is passed to the group for
     * membership assignment. If the group does not exist, no assignment
     * is made.</p>
     *
     * @param groupId unique ID of the group to which the device should be added
     * @param macAddress MAC address of the device being assigned
     * @return true if the device was successfully added to the group;
     *         false if the group does not exist or the group does not
     *         add the member
     * @throws NullPointerException if the MAC address is null
     */
    public boolean assignDevice(String groupId, MacAddress macAddress) {
        Objects.requireNonNull(macAddress, "macAddress must not be null");
        DeviceGroup group = groups.get(groupId);
        return group != null && group.addMember(macAddress);
    }

    /**
     * Finds all groups that contain a device with the given MAC address.
     *
     * <p>The method checks each stored group and returns only the groups
     * where the specified device is already a member. If the MAC address
     * is null, an empty list is returned.</p>
     *
     * @param macAddress MAC address of the device to search for
     * @return list of groups containing the device, or an empty list
     *         if the address is null or the device belongs to no groups
     */
    public List<DeviceGroup> findGroupsForDevice(MacAddress macAddress) {
        if (macAddress == null) {
            return List.of();
        }
        return groups.values().stream()
                .filter(g -> g.contains(macAddress))
                .toList();
    }

    /**
     * Returns a list containing all device groups currently stored
     * in the service.
     *
     * <p>A new list is created, so changes made to the returned list
     * do not directly modify the map used by this service.</p>
     *
     * @return a list of all currently stored device groups
     */
    public List<DeviceGroup> getAllGroups() {
        return new ArrayList<>(groups.values());
    }
}
