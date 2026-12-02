package com.sit.ipmanager.core.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Logical grouping of network devices (e.g., Lab Workstations, Faculty Laptops, IoT)
 * used to scope DNS filtering policies and schedules.
 */
public class DeviceGroup {

    private final String id;
    private final String name;
    private final String description;
    private final Set<MacAddress> memberMacs = new LinkedHashSet<>();

    public DeviceGroup(String id, String name, String description) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null").trim();
        this.description = description != null ? description.trim() : "";
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public synchronized boolean addMember(MacAddress macAddress) {
        Objects.requireNonNull(macAddress, "macAddress must not be null");
        return memberMacs.add(macAddress);
    }

    public synchronized boolean removeMember(MacAddress macAddress) {
        return macAddress != null && memberMacs.remove(macAddress);
    }

    public synchronized boolean contains(MacAddress macAddress) {
        return macAddress != null && memberMacs.contains(macAddress);
    }

    public synchronized Set<MacAddress> getMemberMacs() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(memberMacs));
    }
}
