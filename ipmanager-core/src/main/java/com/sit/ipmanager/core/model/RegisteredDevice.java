
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Represents a network device that has been officially registered and
 * authorized in the network inventory.
 *
 * <p>Each registered device has a unique ID and a required hardware
 * {@link MacAddress}. It can also have an assigned {@link IPAddress},
 * hostname, owner, department, and additional notes.
 *
 * <p>The hostname, owner, department, and notes are optional text fields.
 * Leading and trailing whitespace is removed from these values, and
 * {@code null} values are stored as empty strings.
 *
 * <p>The class allows device information such as its assigned IP address,
 * hostname, ownership, department, and notes to be updated after registration.
 * However, its unique ID, MAC address, and registration timestamp cannot be
 * changed through this class.
 *
 * <p>Implements {@link NetworkEntity} so the device can be identified by
 * its unique ID.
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
     * Creates a new registered device with the supplied identification,
     * network information, ownership details, and registration timestamp.
     *
     * <p>The ID and MAC address are required and cannot be {@code null}.
     * The assigned IP address is optional and may be {@code null} if the
     * device does not currently have an assigned IP address.
     *
     * <p>The hostname, owner, department, and notes are trimmed before
     * storage. If any of these values is {@code null}, an empty string is
     * stored instead.
     *
     * <p>If no registration timestamp is provided, the current time is
     * used automatically.
     *
     * @param id unique identifier for this registered device record; must not be {@code null}
     * @param macAddress hardware MAC address used to identify the device; must not be {@code null}
     * @param assignedIp IP address currently assigned to the device, or {@code null} if unassigned
     * @param hostname optional hostname of the device; leading and trailing whitespace is removed, and {@code null} becomes an empty string
     * @param owner person or team responsible for the device; leading and trailing whitespace is removed, and {@code null} becomes an empty string
     * @param department department or organizational unit associated with the device; leading and trailing whitespace is removed, and {@code null} becomes an empty string
     * @param notes additional information about the device; leading and trailing whitespace is removed, and {@code null} becomes an empty string
     * @param registeredAt date and time when the device was registered; defaults to {@link Instant#now()} if {@code null}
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
     * Returns the unique ID assigned to this registered device.
     *
     * <p>This ID is used to identify the device record in the network
     * inventory and through the {@link NetworkEntity} interface.
     *
     * @return the unique entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the hardware MAC address associated with this device.
     *
     * <p>The MAC address is required when the device record is created
     * and cannot be changed through this class.
     *
     * @return the device's {@link MacAddress}
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Returns the IP address currently assigned to this device.
     *
     * <p>The returned value may be {@code null} if no IP address has been
     * assigned to the device.
     *
     * @return the assigned {@link IPAddress}, or {@code null} if unassigned
     */
    public IPAddress getAssignedIp() {
        return assignedIp;
    }

    /**
     * Changes the IP address assigned to this device.
     *
     * <p>This method also allows the current IP assignment to be cleared
     * by passing {@code null}.
     *
     * @param assignedIp new IP address to assign, or {@code null} to remove the current assignment
     */
    public void setAssignedIp(IPAddress assignedIp) {
        this.assignedIp = assignedIp;
    }

    /**
     * Returns the hostname recorded for this device.
     *
     * <p>The hostname is trimmed when it is stored. If no hostname was
     * provided, this method returns an empty string.
     *
     * @return the trimmed hostname, or an empty string if none was provided
     */
    public String getHostname() {
        return hostname;
    }

    /**
     * Updates the hostname recorded for this device.
     *
     * <p>Leading and trailing whitespace is removed from the supplied value.
     * If {@code null} is provided, the hostname is set to an empty string.
     *
     * @param hostname new hostname for the device; trimmed before storage, with {@code null} converted to an empty string
     */
    public void setHostname(String hostname) {
        this.hostname = hostname != null ? hostname.trim() : "";
    }

    /**
     * Returns the name of the person or team responsible for this device.
     *
     * <p>The owner value is trimmed when stored. If no owner was provided,
     * this method returns an empty string.
     *
     * @return the trimmed owner name or team label, or an empty string if none was provided
     */
    public String getOwner() {
        return owner;
    }

    /**
     * Updates the person or team recorded as responsible for this device.
     *
     * <p>Leading and trailing whitespace is removed from the supplied value.
     * If {@code null} is provided, the owner field is set to an empty string.
     *
     * @param owner new owner name or team label; trimmed before storage, with {@code null} converted to an empty string
     */
    public void setOwner(String owner) {
        this.owner = owner != null ? owner.trim() : "";
    }

    /**
     * Returns the department or organizational unit associated with this device.
     *
     * <p>If no department was provided, this method returns an empty string.
     *
     * @return the trimmed department name, or an empty string if none was provided
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Changes the department associated with this device.
     *
     * <p>Leading and trailing whitespace is removed from the new department
     * name. If {@code null} is provided, the department field is set to an
     * empty string.
     *
     * @param department new department name; trimmed before storage, with {@code null} converted to an empty string
     */
    public void setDepartment(String department) {
        this.department = department != null ? department.trim() : "";
    }

    /**
     * Returns the additional notes recorded for this device.
     *
     * <p>These notes can contain useful inventory information about the
     * device. If no notes were provided, this method returns an empty string.
     *
     * @return the trimmed notes, or an empty string if none were provided
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Updates the additional notes stored for this device.
     *
     * <p>Leading and trailing whitespace is removed from the supplied text.
     * If {@code null} is provided, the notes field is set to an empty string.
     *
     * @param notes new notes describing the device; trimmed before storage, with {@code null} converted to an empty string
     */
    public void setNotes(String notes) {
        this.notes = notes != null ? notes.trim() : "";
    }

    /**
     * Returns the date and time when this device was registered in the
     * network inventory.
     *
     * <p>This timestamp is assigned during construction and cannot be
     * changed through this class.
     *
     * @return the device registration timestamp
     */
    public Instant getRegisteredAt() {
        return registeredAt;
    }
}
