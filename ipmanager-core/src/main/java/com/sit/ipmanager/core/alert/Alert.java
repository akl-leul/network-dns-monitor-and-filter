package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents the common information and behavior shared by all network alerts.
 *
 * <p>This is an abstract base class, which means it is designed to be extended
 * by other alert classes rather than used directly. It provides the basic details
 * that every alert needs, including its unique ID, event type, severity level,
 * descriptive message, creation time, and acknowledgment status.
 *
 * <p>When a specific alert class extends this class, it automatically inherits
 * these common properties and methods. This helps keep alert-related information
 * consistent throughout the application.
 *
 * <p>Each alert must have a valid ID, type, severity, and message. If no timestamp
 * is provided when the alert is created, the current date and time are used
 * automatically. A newly created alert is normally unacknowledged until someone
 * reviews and acknowledges it.
 */
public abstract class Alert {

    private final String id;
    private final AlertType type;
    private final AlertSeverity severity;
    private final String message;
    private final Instant timestamp;
    private boolean acknowledged;

    /**
     * Creates a new alert and automatically generates a unique ID for it.
     *
     * <p>The alert starts with an unacknowledged status. Its ID is generated
     * using a random UUID, so each newly created alert receives its own
     * identifier. The event type, severity, and message describe what happened
     * and how important the event is.
     *
     * <p>If the supplied timestamp is null, the current date and time are used
     * instead.
     *
     * @param type the type of network event that caused the alert
     * @param severity the seriousness or importance of the alert
     * @param message a readable description explaining what happened
     * @param timestamp the date and time when the event occurred; if null,
     *                  the current date and time will be used
     * @throws NullPointerException if the type, severity, or message is null
     */
    protected Alert(AlertType type, AlertSeverity severity, String message, Instant timestamp) {
        this(UUID.randomUUID().toString(), type, severity, message, timestamp, false);
    }

    /**
     * Creates an alert using the provided ID and acknowledgment status.
     *
     * <p>This constructor allows an alert to be created with an existing ID
     * instead of generating a new one. It is especially useful when loading
     * previously saved alerts from storage or rebuilding alert objects from
     * existing data.
     *
     * <p>It also allows the acknowledgment status to be restored, so an alert
     * that was already reviewed does not need to start as unacknowledged again.
     * If the timestamp is null, the current date and time are used.
     *
     * @param id the unique identifier assigned to this alert
     * @param type the type of network event that caused the alert
     * @param severity the seriousness or importance of the alert
     * @param message a readable description explaining what happened
     * @param timestamp the date and time when the event occurred; if null,
     *                  the current date and time will be used
     * @param acknowledged true if the alert has already been reviewed and
     *                     acknowledged, or false otherwise
     * @throws NullPointerException if the ID, type, severity, or message is null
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
     * Returns the unique ID of this alert.
     *
     * <p>The ID can be used to identify a particular alert when storing,
     * retrieving, displaying, or managing alerts in the application.
     *
     * @return the alert's ID as text
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the type of this alert.
     *
     * <p>The type tells you what kind of network event caused the alert.
     *
     * @return the alert type
     */
    public AlertType getType() {
        return type;
    }

    /**
     * Returns the severity of this alert.
     *
     * <p>The severity tells you how serious or important the event is, which
     * can help decide what to deal with first.
     *
     * @return the severity level
     */
    public AlertSeverity getSeverity() {
        return severity;
    }

    /**
     * Returns the message that describes this alert.
     *
     * <p>This is the readable explanation of what happened.
     *
     * @return the alert message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the date and time of this alert.
     *
     * <p>If no time was supplied when the alert was created, this is the time
     * at which the alert object was created.
     *
     * @return the timestamp
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    /**
     * Checks whether this alert has been acknowledged.
     *
     * <p>An acknowledged alert is one that has been marked as reviewed.
     *
     * @return true if the alert has been acknowledged, or false otherwise
     */
    public boolean isAcknowledged() {
        return acknowledged;
    }

    /**
     * Marks this alert as acknowledged.
     *
     * <p>Use this once someone has reviewed the alert. Calling it again has no
     * further effect, and this class has no method to reverse it.
     */
    public void acknowledge() {
        this.acknowledged = true;
    }

    /**
     * Returns a short, readable summary of this alert.
     *
     * <p>The summary is laid out as {@code [severity] type (timestamp): message}.
     * It is useful for logs and debugging. The ID and acknowledgment status
     * are not included.
     *
     * @return the alert summary as text
     */
    @Override
    public String toString() {
        return "[" + severity + "] " + type + " (" + timestamp + "): " + message;
    }
}
