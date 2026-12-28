package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Instant;

/**
 * Represents an alert that is created when an unfamiliar or unauthorized
 * device is discovered on the network.
 *
 * <p>A device is considered unknown when it is not found in the network's
 * registered device inventory or when it has not been recognized as an
 * authorized device. Discovering such a device may indicate that a new
 * device has joined the network or that an unauthorized device is
 * attempting to access it.
 *
 * <p>This class extends {@link Alert} and stores the IP address and
 * MAC address of the unknown device. These details help network
 * administrators identify the device and investigate whether it
 * should be allowed to remain connected.
 *
 * <p>Every alert created by this class automatically uses the type
 * {@link AlertType#UNKNOWN_DEVICE} and the severity level
 * {@link AlertSeverity#WARNING}.
 */
public class UnknownDeviceAlert extends Alert {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;

    /**
     * Creates a new alert when an unknown device is discovered
     * on the network.
     *
     * <p>The alert automatically receives the UNKNOWN_DEVICE type and
     * WARNING severity level. It also creates a default message containing
     * the IP address and MAC address of the discovered device. This allows
     * users to identify the device without needing to search for its
     * network information separately.
     *
     * <p>The alert starts with an unacknowledged status. If no timestamp
     * is provided, the current date and time are used automatically.
     *
     * <p>The addresses are not checked, so a {@code null} value appears as
     * "null" in the message.
     *
     * @param ipAddress the IP address assigned to or observed from
     *                  the unknown device
     * @param macAddress the hardware address that identifies the
     *                   network interface of the unknown device
     * @param timestamp the date and time when the device was first
     *                  detected on the network; if null, the current
     *                  date and time will be used
     */
    public UnknownDeviceAlert(IPAddress ipAddress, MacAddress macAddress, Instant timestamp) {
        super(AlertType.UNKNOWN_DEVICE, AlertSeverity.WARNING,
                "Unknown device discovered with IP " + ipAddress + " and MAC " + macAddress,
                timestamp);
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
    }

    /**
     * Creates an unknown-device alert using an existing ID, a custom
     * message, and a specified acknowledgment status.
     *
     * <p>This constructor is mainly used when loading or restoring
     * an alert that was previously saved in the application. It allows
     * the original alert information to be provided, including the
     * device addresses, message, and acknowledgment status.
     *
     * <p>The alert type is automatically set to UNKNOWN_DEVICE, and
     * its severity is set to WARNING. The supplied acknowledgment
     * value preserves whether the alert has already been reviewed.
     *
     * @param id the unique identifier assigned to this alert
     * @param ipAddress the IP address assigned to or observed from
     *                  the unknown device
     * @param macAddress the hardware address of the unknown device's
     *                   network interface
     * @param message a custom readable description explaining why
     *                the unknown-device alert was created
     * @param timestamp the date and time when the device was first
     *                  detected; if null, the current date and time
     *                  will be used
     * @param acknowledged true if the alert has already been reviewed
     *                     and acknowledged, or false otherwise
     * @throws NullPointerException if {@code id} or {@code message} is
     *                              {@code null}
     */
    public UnknownDeviceAlert(String id, IPAddress ipAddress, MacAddress macAddress,
                              String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.UNKNOWN_DEVICE, AlertSeverity.WARNING, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
    }

    /**
     * Returns the IP address associated with the unknown device.
     *
     * <p>This address helps users identify the device's network location
     * and investigate its connection to the network.
     *
     * @return the IP address of the unknown device
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }

    /**
     * Returns the MAC address associated with the unknown device.
     *
     * <p>The MAC address is used to identify the device's network
     * interface. It can help administrators distinguish this device
     * from other devices connected to the network.
     *
     * @return the MAC address of the unknown device
     */
    public MacAddress getMacAddress() {
        return macAddress;
    }
}
