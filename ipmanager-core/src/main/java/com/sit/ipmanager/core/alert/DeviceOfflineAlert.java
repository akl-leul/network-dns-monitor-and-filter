package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import java.time.Instant;

/**
 * Alert raised when a monitored device stops responding on the network.
 *
 * <p>This subclass of {@link Alert} always uses {@link AlertType#DEVICE_OFFLINE} and
 * {@link AlertSeverity#WARNING}, while also storing the {@link IPAddress} of the
 * affected device so callers can identify which host went offline.
 */
public class DeviceOfflineAlert extends Alert {

    private final IPAddress ipAddress;

    /**
     * Creates a new unacknowledged offline alert with a default message that includes
     * the device's IP address.
     *
     * @param ipAddress the IP address of the device that stopped responding
     * @param timestamp when the device was detected as offline, or {@code null} to use the current time
     */
    public DeviceOfflineAlert(IPAddress ipAddress, Instant timestamp) {
        super(AlertType.DEVICE_OFFLINE, AlertSeverity.WARNING,
                "Device with IP " + ipAddress + " is offline or unresponsive",
                timestamp);
        this.ipAddress = ipAddress;
    }

    /**
     * Creates an offline alert with explicit identity, custom message text, and
     * acknowledgment state, typically used when restoring a previously recorded alert.
     *
     * @param id unique identifier for this alert
     * @param ipAddress the IP address of the device that stopped responding
     * @param message custom human-readable description of the offline event
     * @param timestamp when the device was detected as offline, or {@code null} to use the current time
     * @param acknowledged whether the alert has already been reviewed and acknowledged
     */
    public DeviceOfflineAlert(String id, IPAddress ipAddress, String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.DEVICE_OFFLINE, AlertSeverity.WARNING, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
    }

    /**
     * Returns the IP address of the device that triggered this alert.
     *
     * @return the affected {@link IPAddress}
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }
}
