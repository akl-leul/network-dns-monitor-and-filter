
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Stores the consent decision for monitoring a particular device and filtering
 * its DNS traffic.
 *
 * <p>Each consent record has a unique ID and is linked to a device through its
 * MAC address. It also stores whether consent has been granted, when the
 * decision was recorded, who recorded it, and any additional notes.
 *
 * <p>This class implements {@link NetworkEntity}, which allows each consent
 * record to be identified using its unique ID. The consent information can be
 * used to determine whether the application is allowed to monitor a device.
 */
public class DeviceConsent implements NetworkEntity {

    private final String id;
    private final MacAddress macAddress;
    private boolean consented;
    private final Instant recordedAt;
    private String recordedBy;
    private String notes;

    /**
     * Creates a consent record for a device.
     *
     * <p>The constructor checks that the record ID and device MAC address are
     * not {@code null}, since both are required to identify the consent record
     * and the device it belongs to.
     *
     * <p>If no recording timestamp is provided, the current date and time are
     * used. The actor name and notes are also cleaned up by removing
     * unnecessary spaces at the beginning and end. If the actor name is
     * {@code null}, it is set to {@code "system"}. If the notes are
     * {@code null}, they are stored as an empty string.
     *
     * @param id         the unique ID used to identify this consent record;
     *                   must not be {@code null}
     * @param macAddress the MAC address of the device this consent record
     *                   belongs to; must not be {@code null}
     * @param consented  {@code true} if device monitoring and DNS filtering
     *                   are allowed, or {@code false} if permission has not
     *                   been granted or has been revoked
     * @param recordedAt the date and time when the consent decision was
     *                   recorded; the current time is used if {@code null}
     * @param recordedBy the name of the user or system that recorded the
     *                   decision; defaults to {@code "system"} if
     *                   {@code null}
     * @param notes      additional information about the consent decision;
     *                   defaults to an empty string if {@code null}
     * @throws NullPointerException if {@code id} or {@code macAddress}
     *                               is {@code null}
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
        this.notes = notes != null ?
