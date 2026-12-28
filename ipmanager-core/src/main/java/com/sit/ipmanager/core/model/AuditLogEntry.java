package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Holds a permanent record of an administrative or security-related action
 * taken inside the application.
 *
 * <p>Audit log entries give administrators a clear history of important system
 * activity, capturing who carried out an action, what they did, which resource
 * was affected, when it happened, and any extra context about the event.
 *
 * <p>For instance, an entry might log when an administrator adds a new device,
 * updates a network setting, or makes another system-level change.
 *
 * <p>Because this is a record, its values cannot be changed once created. The
 * ID, actor, and action are required, while optional fields automatically fall
 * back to sensible defaults if they are left out.
 *
 * @param id        the unique identifier for this audit log entry so it can be
 *                  told apart from others; cannot be {@code null}
 * @param actor     the username or identifier of the person or system that
 *                  performed the action; cannot be {@code null}
 * @param action    the name or code describing what was done; cannot be
 *                  {@code null}
 * @param target    the entity, IP address, or other resource affected by the
 *                  action; defaults to an empty string if {@code null}
 * @param timestamp the date and time when the action was logged; defaults to
 *                  {@link Instant#now()} if {@code null}
 * @param details   extra human-readable notes or metadata explaining the
 *                  action; defaults to an empty string if {@code null}
 */
public record AuditLogEntry(
        String id,
        String actor,
        String action,
        String target,
        Instant timestamp,
        String details
) {
    /**
     * Checks that the required fields are present and fills in default values
     * for any missing optional details when a new audit log entry is created.
     *
     * <p>The ID, actor, and action are essential for identifying the event and
     * cannot be {@code null}. If any of those three is missing, this
     * constructor throws a {@link NullPointerException}.
     *
     * <p>If the target or extra details are {@code null}, they are saved as
     * empty strings instead. If no timestamp is provided, the current date and
     * time are recorded automatically.
     */
    public AuditLogEntry {
