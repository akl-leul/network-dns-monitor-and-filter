package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Represents an authorized, explicitly registered inventory device. */
public class RegisteredDevice implements NetworkEntity {

    private final String id;
    private final MacAddress macAddress;
    private IPAddress assignedIp;
    private String hostname;
    private String owner;
    private String department;
    private String notes;
    private final Instant registeredAt;

    public RegisteredDevice(
            String id,
            MacAddress macAddress,
            IPAddress assignedIp,
            String hostname,
            String owner,
            String department,
            String notes,
            Instant registeredAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.macAddress = Objects.requireNonNull(macAddress, "macAddress must not be null");
        this.assignedIp = assignedIp;
        this.hostname = hostname != null ? hostname.trim() : "";
        this.owner = owner != null ? owner.trim() : "";
        this.department = department != null ? department.trim() : "";
        this.notes = notes != null ? notes.trim() : "";
        this.registeredAt = registeredAt != null ? registeredAt : Instant.now();
    }

    @Override
    public String getId() {
        return id;
    }

    public MacAddress getMacAddress() {
        return macAddress;
    }

    public IPAddress getAssignedIp() {
        return assignedIp;
    }

    public void setAssignedIp(IPAddress assignedIp) {
        this.assignedIp = assignedIp;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname != null ? hostname.trim() : "";
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner != null ? owner.trim() : "";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department != null ? department.trim() : "";
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes.trim() : "";
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }
}
