package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Immutable security/administration audit log entry recording administrative actions.
 */
public record AuditLogEntry(
        String id,
        String actor,
        String action,
        String target,
        Instant timestamp,
        String details
) {
    public AuditLogEntry {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(actor, "actor must not be null");
        Objects.requireNonNull(action, "action must not be null");
        target = target != null ? target : "";
        timestamp = timestamp != null ? timestamp : Instant.now();
        details = details != null ? details : "";
    }
}
