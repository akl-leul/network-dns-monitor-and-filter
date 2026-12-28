package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Keeps a clear record of whether a user or administrator has explicitly given
 * permission for the application to monitor a specific device and filter its
 * DNS traffic.
 *
 * <p>Because this class implements {@link NetworkEntity}, every consent entry
 * can be uniquely identified by its ID. It also tracks which device the choice
 * applies to using its {@link MacAddress}, whether consent is currently granted
 * or revoked, when the record was first created, who recorded or last updated
 * the decision, and any helpful notes explaining the context.
 */
public class DeviceConsent implements NetworkEntity {

    private final String id;
    private final MacAddress macAddress;
    private boolean consented;
    private final Instant recordedAt;
    private String recordedBy;
    private String notes;

    /**
     * Creates a new consent record for a device, making sure the required
     * identifiers are present and cleaning up any optional details before
     * saving them.
     *
     * <p>The consent record ID and the device's MAC address cannot be
     * {@code null}. If no timestamp is provided, the current date and time are
     * recorded automatically. Extra spaces at the start or end of the actor
     * name and notes are trimmed off, with missing actor names defaulting to
     * {@code "system"} and missing notes stored as an empty string.
     *
     * @param id         the unique identifier for this consent record; cannot
     *                   be {@code null}
     * @param macAddress the hardware MAC address of the device this consent
     *                   applies to; cannot be {@code null}
     * @param consented  {@code true} if monitoring and DNS filtering are
     *                   allowed for this device, or {@code false} if they are
     *                   not
     * @param recordedAt the date and time when this consent decision was
     *                   recorded; defaults to {@link Instant#now()} if
     *                   {@code null}
     * @param recordedBy the name of the user or system that recorded this
     *                   decision; trimmed before saving and defaults to
     *                   {@code "system"} if {@code null}
     * @param notes      optional extra details or audit notes about the
     *                   decision; trimmed before saving and defaults to an
     *                   empty string if {@code null}
     * @throws NullPointerException if either {@code id} or {@code macAddress}
     *                              is {@code null}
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


            
