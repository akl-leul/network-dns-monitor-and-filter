package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Shared base class for alerts created when noteworthy network events happen.
 *
 * <p>Subclasses extend this type to represent specific alert kinds while inheriting
 * core identity, severity, message text, timing, and acknowledgment state. Every
 * alert requires a non-null ID, type, severity, and message; if no timestamp is
 * supplied, the current instant is recorded automatically.
 */
public abstract class Alert {

    private final String id;
    private final AlertType type;
    private final AlertSeverity severity;
    private final String message;
    private final Instant timestamp;
    private boolean acknowledged;

    /**
     * Creates a new unacknowledged alert with a randomly generated UUID string.
     *
     * @param type the category of network event that triggered the alert
     * @param severity how serious the alert is
     * @param message human-readable details explaining what happened
     * @param timestamp when the event occurred, or {@code null} to use {@link Instant#now()}
     * @throws NullPointerException if {@code type}, {@code severity}, or {@code message} is {@code null}
     */
    protected Alert(AlertType type, AlertSeverity severity, String message, Instant timestamp) {
        this(UUID.randomUUID().toString(), type, severity, message, timestamp, false);
    }

    /**
     * Creates an alert with explicit identity and acknowledgment state, typically used
     * when reloading or reconstructing stored alerts.
     *
     * @param id unique identifier for the alert
     * @param type the category of network event that triggered the alert
     * @param severity how serious the alert is
     * @param message human-readable details explaining what happened
     * @param timestamp when the event occurred, or {@code null} to use {@link Instant#now()}
     * @param acknowledged whether the alert has already been reviewed and acknowledged
     * @throws NullPointerException if {@code id}, {@code type}, {@code severity}, or {@code message} is {@code null}
     */
    protected Alert(String id, AlertType type, AlertSeverity severity, String message, Instant timestamp, boolean acknowledged) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.severity = Objects.requireNonNull(severity, "severity must not be null");
        this.message = Objects.requireNonNull(message, "message must not be null");
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.acknowledged = acknowledged;
    }

    /**
     * Returns the unique identifier for this alert.
     *
     * @return the alert ID string
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the category of event that produced this alert.
     *
     * @return the {@link AlertType}
     */
    public AlertType getType() {
        return type;
    }

    /**
     * Returns how severe this alert is.
     *
     * @return the {@link AlertSeverity}
     */
    public AlertSeverity getSeverity() {
        return severity;
    }

    /**
     * Returns the human-readable message describing the alert.
     *
     * @return the alert message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the time when this alert was recorded (or defaulted at construction).
     *
     * @return the alert timestamp as an {@link Instant}
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Reports whether this alert has been acknowledged.
     *
     * @return {@code true} if acknowledged, otherwise {@code false}
     */
    public boolean isAcknowledged() {
        return acknowledged;
    }

    /**
     * Marks this alert as acknowledged.
     */
    public void acknowledge() {
        this.acknowledged = true;
    }

    /**
     * Formats the alert as a concise summary containing severity, type, timestamp, and message.
     *
     * @return a readable string representation of this alert
     */
    @Override
    public String toString() {
        return "[" + severity + "] " + type + " (" + timestamp + "): " + message;
    }
}
