package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Instant;

/**
 * Alert raised when a device that is not in the known inventory or is not
 * authorized appears on the network.
 *
 * <p>This subclass of {@link Alert} always uses {@link AlertType#UNKNOWN_DEVICE}
 * and {@link AlertSeverity#WARNING}, and stores both the {@link IPAddress} and
 * {@link MacAddress} of the unrecognized host so operators can investigate it.
 */
public class UnknownDeviceAlert extends Alert {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;

    /**
     * Creates a new unacknowledged unknown-device alert with a default message
     * containing both the IP address and MAC address.
     *
     * @param ipAddress the IP address observed on the unrecognized device
     * @param macAddress the hardware MAC address of the unrecognized device
     * @param timestamp when the device was first spotted, or {@code null} to use the current time
     */
    public UnknownDeviceAlert(IPAddress ipAddress, MacAddress macAddress, Instant timestamp) {
        super(AlertType.UNKNOWN_DEVICE, AlertSeverity.WARNING,
                "Unknown device discovered with IP " + ipAddress + " and MAC " + macAddress,
                timestamp);
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
    }

    /**
     * Creates an unknown-device alert with explicit identity, custom message text,
     * and acknowledgment state, typically used when reloading a stored alert.
     *
     * @param id unique identifier for this alert
     * @param ipAddress the IP address observed on the unrecognized device
     * @param macAddress the hardware MAC address of the unrecognized device
     * @param message custom human-readable description of the event
     * @param timestamp when the device was first spotted, or {@code null} to use the current time
     * @param acknowledged whether the alert has already been reviewed and acknowledged
     */
    public UnknownDeviceAlert(String id, IPAddress ipAddress, MacAddress macAddress,
                              String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.UNKNOWN_DEVICE, AlertSeverity.WARNING, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
    }

    /**
     * Returns the IP address associated with the unrecognized device.
     *
     * @return the device's {@link IPAddress}
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }

    /**
     * Returns the MAC address associated with the unrecognized device.
     *
     * @return the device's {@link MacAddress}
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }
}
