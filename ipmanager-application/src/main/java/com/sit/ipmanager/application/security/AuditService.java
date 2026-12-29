package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.AuditLogEntry;

import java.time.Instant;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Keeps a record of administrative actions and important policy changes
 * performed within the application.
 *
 * <p>This service creates audit log entries containing information about
 * who performed an action, what action was performed, which target was
 * affected, and any additional details.
 *
 * <p>Entries are stored in a thread-safe collection, with the newest entry
 * placed first. To prevent the audit trail from growing without limit,
 * the service keeps only a fixed maximum number of entries and removes
 * the oldest ones when that limit is exceeded.
 */
public class AuditService {

    private final int maxEntries;
    private final Deque<AuditLogEntry> entries = new ConcurrentLinkedDeque<>();

    /**
     * Creates an audit service with a specified maximum number of entries.
     *
     * <p>The maximum is never allowed to be less than 50. If a smaller value
     * is provided, the service uses 50 as the limit.
     *
     * @param maxEntries the requested maximum number of audit entries to keep
     */
    public AuditService(int maxEntries) {
        this.maxEntries = Math.max(50, maxEntries);
    }

    /**
     * Creates an audit service with a default storage limit of 1,000 entries.
     */
    public AuditService() {
        this(1000);
    }

    /**
     * Records an administrative action or policy-related event in the audit
     * trail.
     *
     * <p>A unique ID and the current timestamp are assigned automatically.
     * The new entry is placed at the beginning of the collection, making it
     * the most recent entry. If the number of stored entries exceeds the
     * configured limit, the oldest entries are removed.
     *
     * @param actor the person or account responsible for the action
     * @param action a description of the action that was performed
     * @param target the resource or item affected by the action
     * @param details additional information about the event
     * @return the audit log entry that was created and stored
     * @throws NullPointerException if the actor or action is null
     */
    public AuditLogEntry record(String actor, String action, String target, String details) {
        Objects.requireNonNull(actor, "actor must not be null");
        Objects.requireNonNull(action, "action must not be null");
        AuditLogEntry entry = new AuditLogEntry(
                UUID.randomUUID().toString(),
                actor,
                action,
                target,
                Instant.now(),
                details
        );
        entries.addFirst(entry);
        while (entries.size() > maxEntries) {
            entries.pollLast();
        }
        return entry;
    }

    /**
     * Retrieves the most recent audit log entries, up to the requested limit.
     *
     * <p>Entries are returned starting with the newest. The requested limit
     * is always treated as at least one, so a value smaller than one results
     * in at most one entry being requested.
     *
     * @param limit the maximum number of recent entries to return
     * @return a list of the most recent audit entries, limited by the supplied value
     */
    public List<AuditLogEntry> getRecentEntries(int limit) {
        return entries.stream().limit(Math.max(1, limit)).toList();
    }

    /**
     * Returns the current number of audit entries stored in the service.
     *
     * @return the number of entries currently in the audit trail
     */
    public long count() {
        return entries.size();
    }
}
