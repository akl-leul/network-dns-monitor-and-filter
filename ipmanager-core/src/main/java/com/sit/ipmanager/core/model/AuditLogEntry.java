```java
package com.sit.ipmanager.core.model;

import java.time.Instant;
import java.util.Objects;

/**
 * Stores a record of an administrative or security-related action performed
 * within the application.
 *
 * <p>An audit log entry helps keep track of important activities so that
 * administrators can review what happened in the system. It records who
 * performed an action, what action was performed, which resource was
 * affected, when the action occurred, and any additional information
 * related to the event.
 *
 * <p>For example, an entry can record when an administrator creates a
 * device, changes a network setting, or performs another administrative
 * operation.
 *
 * <p>This is an immutable record, meaning its values cannot be changed
 * after it has been created. The ID, actor, and action are required.
 * Optional values are given default values when they are not provided.
 *
 * @param id        the unique identifier used to distinguish this audit
 *                  record from other records; must not be {@code null}
 * @param actor     the username or identifier of the user or system that
 *                  performed the action; must not be {@code null}
 * @param action    the name or code describing what operation was performed;
 *                  must not be {@code null}
 * @param target    the entity, IP address, or other resource affected by
 *                  the action; defaults to an empty string if {@code null}
 * @param timestamp the date and time when the action was recorded;
 *                  defaults to {@link Instant#now()} if {@code null}
 * @param details   additional readable information or metadata describing
 *                  the action; defaults to an empty string if {@code null}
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
     * Validates the required values and provides default values for optional
     * information when a new audit log entry is created.
     *
     * <p>The ID, actor, and action describe the basic information about the
     * event and must not be {@code null}. If any of these values is missing,
     * the constructor throws a {@link NullPointerException}.
     *
     * <p>If the target or additional details are {@code null}, they are
     * replaced with empty strings. If the timestamp is {@code null},
