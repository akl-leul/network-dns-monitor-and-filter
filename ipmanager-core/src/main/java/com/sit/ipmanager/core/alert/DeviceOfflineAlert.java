```java
package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import java.time.Instant;

/**
 * Represents an alert that is created when a monitored network device
 * stops responding or becomes unreachable.
 *
 * <p>This class extends {@link Alert}, so it inherits common alert
 * information such as the unique ID, message, timestamp, severity,
 * and acknowledgment status. It also adds the IP address of the
 * device that is no longer responding, allowing users to identify
 * exactly which device caused the alert.
 *
 * <p>Every alert created by this class automatically uses
 * {@link AlertType#DEVICE_OFFLINE} as its type and
 * {@link AlertSeverity#WARNING} as its severity. These values are
 * fixed and do not need to be provided when creating the alert.
 */
public class DeviceOfflineAlert extends Alert {

    private final IPAddress ipAddress;

    /**
     * Creates a new alert when a device is detected as offline.
     *
     * <p>A unique ID is generated automatically, and a default message
     * is created using the IP address of the affected device. The alert
     * starts with an unacknowledged status, meaning it has not yet been
     * marked as reviewed.
     *
     * <p>This constructor does not check whether the IP address is null.
     * If null is provided, the alert will still be created, and the
     * default message will contain the word "null" instead of an IP address.
     *
     * <p>If no timestamp is provided, the current date and time are used
     * automatically.
     *
     * @param ipAddress the IP address of the device that stopped responding;
     *                  this value can be null
     * @param timestamp the date and time when the device was detected
     *                  as offline; if null, the current date and time
     *                  will be used
     */
    public DeviceOfflineAlert(IPAddress ipAddress, Instant timestamp) {
        super(AlertType.DEVICE_OFFLINE, AlertSeverity.WARNING,
                "Device with IP " + ipAddress + " is offline or unresponsive",
                timestamp);
        this.ipAddress = ipAddress;
    }

    /**
     * Creates an offline alert using information provided by the caller.
     *
     * <p>This constructor is useful when restoring an alert that was
     * previously saved in the application. It allows the original ID,
     * IP address, message, timestamp, and acknowledgment status to be
     * provided so that the alert can be recreated with its previous details.
     *
     * <p>The alert type is automatically set to DEVICE_OFFLINE, and its
     * severity is automatically set to WARNING.
     *
     * <p>The ID and message must not be null because the parent
     * {@link Alert} class checks these values during construction.
     * However, the IP address is not checked and can be null.
     *
     * @param id the unique identifier of the alert; must not be null
     * @param ipAddress the IP address of the device that stopped responding;
     *
