package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable security and administration audit log entry recording an
 * administrative action.
 *
 * <p>Captures who performed the action, what happened, which resource was
 * affected, when it occurred, and any supplementary context.
 *
 * @param id unique identifier for this audit record; must not be {@code null}
 * @param actor username or identifier of the user or system that performed the action; must not be {@code null}
 * @param action name or code describing the administrative operation; must not be {@code null}
 * @param target affected entity, address, or resource; defaults to an empty string if {@code null}
 * @param timestamp time the action was recorded; defaults to {@link Instant#now()} if {@code null}
 * @param details extra human-readable context or metadata; defaults to an empty string if {@code null}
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
     * Validates required fields and normalizes optional text and timestamp values.
     *
     * @throws NullPointerException if {@code id}, {@code actor}, or {@code action} is {@code null}
     */
    public AuditLogEntry {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(actor, "actor must not be null");
        Objects.requireNonNull(action, "action must not be null");
        target = target != null ? target : "";
        timestamp = timestamp != null ? timestamp : Instant.now();
        details = details != null ? details : "";
    }
}
