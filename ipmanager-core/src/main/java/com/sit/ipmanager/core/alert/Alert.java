package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Base class for alerts triggered by network events. */
public abstract class Alert {

    private final String id;
    private final AlertType type;
    private final AlertSeverity severity;
    private final String message;
    private final Instant timestamp;
    private boolean acknowledged;

    protected Alert(AlertType type, AlertSeverity severity, String message, Instant timestamp) {
        this(UUID.randomUUID().toString(), type, severity, message, timestamp, false);
    }

    protected Alert(String id, AlertType type, AlertSeverity severity, String message, Instant timestamp, boolean acknowledged) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.severity = Objects.requireNonNull(severity, "severity must not be null");
        this.message = Objects.requireNonNull(message, "message must not be null");
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.acknowledged = acknowledged;
    }

    public String getId() {
        return id;
    }

    public AlertType getType() {
        return type;
    }

    public AlertSeverity getSeverity() {
        return severity;
    }

    public String getMessage() {
        return message;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public boolean isAcknowledged() {
        return acknowledged;
    }

    public void acknowledge() {
        this.acknowledged = true;
    }

    @Override
    public String toString() {
        return "[" + severity + "] " + type + " (" + timestamp + "): " + message;
    }
}
