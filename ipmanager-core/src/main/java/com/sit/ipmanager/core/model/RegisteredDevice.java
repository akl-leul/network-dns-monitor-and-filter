package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a network device that has been officially registered and approved
 * in the network inventory.
 *
 * <p>Every registered device has a unique ID and a required hardware
 * {@link MacAddress}. It can also store an assigned {@link IPAddress}, a
 * hostname, an owner, a department, and extra notes.
 *
 * <p>The hostname, owner, department, and notes are optional text fields. Any
 * extra spaces at the start or end are removed before saving, and {@code null}
 * values are turned into empty strings instead.
 *
 * <p>You can update a device's assigned IP address, hostname, owner,
 * department, and notes after it has been registered. However, its unique ID,
 * MAC address, and registration timestamp stay fixed once created.
 *
 * <p>Because this class implements {@link NetworkEntity}, each registered
 * device can be tracked and looked up consistently using its unique ID.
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
     * Creates a new registered device record with the given ID, network
     * details, ownership information, and registration timestamp.
     *
     * <p>The ID and MAC address are required and cannot be {@code null}. The
     * assigned IP address is optional and may be {@code null} if the device
     * does not have an IP address assigned yet.
     *
     * <p>Extra spaces at the start or end of the hostname, owner, department,
     * and notes are trimmed off before saving. If any of those four values is
     * {@code null}, an empty string is stored instead.
     *
     * <p>If no registration timestamp is provided ({@code null}), the current
     * date and time are recorded automatically.
     *
     * @param id           the unique identifier for this registered device;
     *                     cannot be {@code null}
     * @param macAddress   the hardware MAC address that identifies this device;
     *                     cannot be {@code null}
     * @param assignedIp   the IP address currently assigned to the device, or
     *                     {@code null} if none is assigned
     * @param hostname     an optional readable name for the device; trimmed
     *                     before saving, and {@code null} becomes an empty
     *                     string
     * @param owner        the person or team responsible for this device;
     *                     trimmed before saving, and {@code null} becomes an
     *                     empty string
     * @param department   the department or group that uses this device;
     *                     trimmed before saving, and {@code null} becomes an
     *                     empty string
     * @param notes        optional extra details about the device; trimmed
     *                     before saving, and {@code null} becomes an empty
     *                     string
     * @param registeredAt the date and time when this device was registered;
     *                     defaults to {@link Instant#now()} if {@code null}
     * @throws NullPointerException if either {@code id} or {@code macAddress}
     *                              is {@code null}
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
     * Gets the unique ID assigned to this registered device.
     *
     * <p>The network inventory and {@link NetworkEntity} interface use this ID
     * to tell one device record apart from another.
     *
     * @return the device's unique entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Gets the hardware MAC address of this device.
     *
     * <p>This value is required when creating the record and cannot be changed
     * later.
     *
     * @return the device's {@link MacAddress}
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Gets the IP address currently assigned to this device, if it has one.
     *
     * @return the assigned {@link IPAddress}, or {@code null} if unassigned
     */
    public IPAddress getAssignedIp() {
        return assignedIp;
    }

    /**
     * Updates the IP address assigned to this device.
     *
     * <p>Pass {@code null} to clear the current IP address assignment.
     *
     * @param assignedIp the new IP address to assign, or {@code null} to
     *                   remove the existing assignment
     */
    public void setAssignedIp(IPAddress assignedIp) {
        this.assignedIp = assignedIp;
    }

    /**
     * Gets the hostname saved for this device, with any leading or trailing
     * spaces already removed.
     *
     * <p>If no hostname was provided, this returns an empty string instead of
     * {@code null}.
     *
     * @return the trimmed hostname, or an empty string if none was given
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * Updates the hostname saved for this device.
     *
     * <p>Extra spaces at the start or end are trimmed off before saving. If
     * {@code null} is passed, an empty string is stored instead.
     *
     * @param hostname the new hostname; trimmed before saving, with
     *                 {@code null} converted to an empty string
     */
    public void setHostname(String hostname) {
        this.hostname = hostname != null ? hostname.trim() : "";
    }

    /**
     * Gets the name of the person or team responsible for this device, with any
     * leading or trailing spaces already removed.
     *
     * <p>If no owner was provided, this returns an empty string instead of
     * {@code null}.
     *
     * @return the trimmed owner name or team label, or an empty string if none
     *         was given
     */
    public String getOwner() {
        return owner;
    }

    /**
     * Updates who is recorded as responsible for this device.
     *
     * <p>Extra spaces at the start or end are trimmed off before saving. If
     * {@code null} is passed, an empty string is stored instead.
     *
     * @param owner the new owner name or team label; trimmed before saving,
     *              with {@code null} converted to an empty string
     */
    public void setOwner(String owner) {
        this.owner = owner != null ? owner.trim() : "";
    }

    /**
     * Gets the department or team associated with this device, with any leading
     * or trailing spaces already removed.
     *
     * <p>If no department was provided, this returns an empty string instead of
     * {@code null}.
     *
     * @return the trimmed department name, or an empty string if none was given
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Updates the department associated with this device.
     *
     * <p>Extra spaces at the start or end are trimmed off before saving. If
     * {@code null} is passed, an empty string is stored instead.
     *
     * @param department the new department name; trimmed before saving, with
     *                   {@code null} converted to an empty string
     */
    public void setDepartment(String department) {
        this.department = department != null ? department.trim() : "";
    }

    /**
     * Gets any extra inventory notes attached to this device, with any leading
     * or trailing spaces already removed.
     *
     * <p>If no notes were provided, this returns an empty string instead of
     * {@code null}.
     *
     * @return the trimmed notes text, or an empty string if none was given
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Updates the extra inventory notes attached to this device.
     *
     * <p>Extra spaces at the start or end are trimmed off before saving. If
     * {@code null} is passed, an empty string is stored instead.
     *
     * @param notes the new notes text; trimmed before saving, with {@code null}
     *              converted to an empty string
     */
    public void setNotes(String notes) {
        this.notes = notes != null ? notes.trim() : "";
    }

    /**
     * Gets the date and time when this device was originally registered in the
     * network inventory.
     *
     * <p>This value is set when the record is created and cannot be changed
     * later.
     *
     * @return the registration timestamp
     */
    public Instant getRegisteredAt() {
        return registeredAt;
    }
}
