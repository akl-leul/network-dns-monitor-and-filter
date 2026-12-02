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
 * Manages logical {@link DeviceGroup} definitions and membership assignments
 * for group-scoped DNS filtering policies.
 */
public class DeviceGroupService {

    private final Map<String, DeviceGroup> groups = new ConcurrentHashMap<>();

    public DeviceGroup createGroup(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Group name must not be blank");
        }
        String id = UUID.randomUUID().toString();
        DeviceGroup group = new DeviceGroup(id, name, description);
        groups.put(id, group);
        return group;
    }

    public Optional<DeviceGroup> findById(String groupId) {
        return groupId == null ? Optional.empty() : Optional.ofNullable(groups.get(groupId));
    }

    public boolean assignDevice(String groupId, MacAddress macAddress) {
        Objects.requireNonNull(macAddress, "macAddress must not be null");
        DeviceGroup group = groups.get(groupId);
        return group != null && group.addMember(macAddress);
    }

    public List<DeviceGroup> findGroupsForDevice(MacAddress macAddress) {
        if (macAddress == null) {
            return List.of();
        }
        return groups.values().stream()
                .filter(g -> g.contains(macAddress))
                .toList();
    }

    public List<DeviceGroup> getAllGroups() {
        return new ArrayList<>(groups.values());
    }
}
