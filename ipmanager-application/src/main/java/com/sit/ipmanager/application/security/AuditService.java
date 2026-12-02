package com.sit.ipmanager.application.security;

import com.sit.ipmanager.core.model.AuditLogEntry;

import java.time.Instant;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Thread-safe bounded audit trail for administrative and policy-change events.
 */
public class AuditService {

    private final int maxEntries;
    private final Deque<AuditLogEntry> entries = new ConcurrentLinkedDeque<>();

    public AuditService(int maxEntries) {
        this.maxEntries = Math.max(50, maxEntries);
    }

    public AuditService() {
        this(1000);
    }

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

    public List<AuditLogEntry> getRecentEntries(int limit) {
        return entries.stream().limit(Math.max(1, limit)).toList();
    }

    public long count() {
        return entries.size();
    }
}
