package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents an authorized, explicitly registered inventory device on the
 * network.
 *
 * <p>Implements {@link NetworkEntity} and tracks the hardware {@link MacAddress},
 * optional static or assigned {@link IPAddress}, trimmed ownership and
 * organizational metadata, notes, and registration timestamp.
 */
public class RegisteredDevice implements NetworkEntity {

    private final String id;
    private final MacAddress macAddress;
    private IPAddress assignedIp;
    private String hostname;
    private String owner;
    private String department;
    private String notes;
    private final Instant registeredAt;

    /**
     * Creates a registered device record after validating required identifiers and
     * normalizing optional text and timestamp fields.
     *
     * @param id unique identifier for this inventory record; must not be {@code null}
     * @param macAddress hardware MAC address of the device; must not be {@code null}
     * @param assignedIp IP address assigned to the device, or {@code null} if unassigned
     * @param hostname optional host label; trimmed and defaults to an empty string if {@code null}
     * @param owner person or team responsible for the device; trimmed and defaults to an empty string if {@code null}
     * @param department organizational unit owning the device; trimmed and defaults to an empty string if {@code null}
     * @param notes optional inventory notes; trimmed and defaults to an empty string if {@code null}
     * @param registeredAt timestamp when the device was registered; defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if {@code id} or {@code macAddress} is {@code null}
     */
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

    /**
     * Returns the unique identifier for this registered device.
     *
     * @return the entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the hardware MAC address of this device.
     *
     * @return the device's {@link MacAddress}
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Returns the IP address currently assigned to this device, if any.
     *
     * @return the assigned {@link IPAddress}, or {@code null} if unassigned
     */
    public IPAddress getAssignedIp() {
        return assignedIp;
    }

    /**
     * Updates the IP address assigned to this device.
     *
     * @param assignedIp new {@link IPAddress}, or {@code null} to clear the assignment
     */
    public void setAssignedIp(IPAddress assignedIp) {
        this.assignedIp = assignedIp;
    }

    /**
     * Returns the trimmed hostname for this device.
     *
     * @return the hostname, or an empty string if none was provided
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * Updates the hostname for this device.
     *
     * @param hostname new hostname; trimmed and defaults to an empty string if {@code null}
     */
    public void setHostname(String hostname) {
        this.hostname = hostname != null ? hostname.trim() : "";
    }

    /**
     * Returns the trimmed owner name for this device.
     *
     * @return the owner label, or an empty string if none was provided
     */
    public String getOwner() {
        return owner;
    }

    /**
     * Updates the owner recorded for this device.
     *
     * @param owner new owner label; trimmed and defaults to an empty string if {@code null}
     */
    public void setOwner(String owner) {
        this.owner = owner != null ? owner.trim() : "";
    }

    /**
     * Returns the trimmed department associated with this device.
     *
     * @return the department name, or an empty string if none was provided
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Updates the department associated with this device.
     *
     * @param department new department name; trimmed and defaults to an empty string if {@code null}
     */
    public void setDepartment(String department) {
        this.department = department != null ? department.trim() : "";
    }

    /**
     * Returns the trimmed notes stored for this device.
     *
     * @return the notes text, or an empty string if none were provided
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Updates the notes stored for this device.
     *
     * @param notes new notes text; trimmed and defaults to an empty string if {@code null}
     */
    public void setNotes(String notes) {
        this.notes = notes != null ? notes.trim() : "";
    }

    /**
     * Returns the timestamp when this device was registered in inventory.
     *
     * @return the registration time
     */
    public Instant getRegisteredAt() {
        return registeredAt;
    }
}
