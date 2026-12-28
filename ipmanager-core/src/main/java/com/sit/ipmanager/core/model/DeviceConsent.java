package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Records explicit network monitoring and DNS filtering consent for a device.
 *
 * <p>Implements {@link NetworkEntity} so consent records can be identified by a
 * unique ID while tracking the target {@link MacAddress}, current consent state,
 * recording timestamp, actor, and explanatory notes.
 */
public class DeviceConsent implements NetworkEntity {

    private final String id;
    private final MacAddress macAddress;
    private boolean consented;
    private final Instant recordedAt;
    private String recordedBy;
    private String notes;

    /**
     * Creates a consent record for a device after validating required identifiers
     * and normalizing optional metadata.
     *
     * @param id unique identifier for this consent record; must not be {@code null}
     * @param macAddress hardware MAC address of the device; must not be {@code null}
     * @param consented {@code true} if monitoring and filtering are permitted, {@code false} otherwise
     * @param recordedAt timestamp when consent was recorded; defaults to {@link Instant#now()} if {@code null}
     * @param recordedBy user or system that recorded the decision; trimmed and defaults to {@code "system"} if {@code null}
     * @param notes optional context or audit notes; trimmed and defaults to an empty string if {@code null}
     * @throws NullPointerException if {@code id} or {@code macAddress} is {@code null}
     */
    public DeviceConsent(
            String id,
            MacAddress macAddress,
            boolean consented,
            Instant recordedAt,
            String recordedBy,
            String notes) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.macAddress = Objects.requireNonNull(macAddress, "macAddress must not be null");
        this.consented = consented;
        this.recordedAt = recordedAt != null ? recordedAt : Instant.now();
        this.recordedBy = recordedBy != null ? recordedBy.trim() : "system";
        this.notes = notes != null ? notes.trim() : "";
    }

    /**
     * Returns the unique identifier for this consent record.
     *
     * @return the entity ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the MAC address of the device covered by this consent record.
     *
     * @return the device's {@link MacAddress}
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }

    /**
     * Indicates whether monitoring and DNS filtering are currently consented for this device.
     *
     * @return {@code true} if consented, {@code false} otherwise
     */
    public boolean isConsented() {
        return consented;
    }

    /**
     * Updates whether consent is granted for this device.
     *
     * @param consented {@code true} to grant consent, {@code false} to revoke it
     */
    public void setConsented(boolean consented) {
        this.consented = consented;
    }

    /**
     * Returns the timestamp when this consent record was created.
     *
     * @return the recording time
     */
    public Instant getRecordedAt() {
        return recordedAt;
    }

    /**
     * Returns the identifier of who last recorded or updated this consent entry.
     *
     * @return the actor name or {@code "system"}
     */
    public String getRecordedBy() {
        return recordedBy;
    }

    /**
     * Updates the actor recorded for this consent entry.
     *
     * @param recordedBy new actor name; trimmed and defaults to {@code "system"} if {@code null}
     */
    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy != null ? recordedBy.trim() : "system";
    }

    /**
     * Returns the trimmed notes attached to this consent record.
     *
     * @return notes text, or an empty string if none were provided
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Updates the notes attached to this consent record.
     *
     * @param notes new notes text; trimmed and defaults to an empty string if {@code null}
     */
    public void setNotes(String notes) {
        this.notes = notes != null ? notes.trim() : "";
    }
}
