package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/** Records explicit network monitoring and DNS filtering consent for a device. */
public class DeviceConsent implements NetworkEntity {

    private final String id;
    private final MacAddress macAddress;
    private boolean consented;
    private final Instant recordedAt;
    private String recordedBy;
    private String notes;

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

    @Override
    public String getId() {
        return id;
    }

    public MacAddress getMacAddress() {
        return macAddress;
    }

    public boolean isConsented() {
        return consented;
    }

    public void setConsented(boolean consented) {
        this.consented = consented;
    }

    public Instant getRecordedAt() {
        return recordedAt;
    }

    public String getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(String recordedBy) {
        this.recordedBy = recordedBy != null ? recordedBy.trim() : "system";
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes.trim() : "";
    }
}
