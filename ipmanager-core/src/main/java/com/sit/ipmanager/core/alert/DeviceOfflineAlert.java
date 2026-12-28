package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import java.time.Instant;

/**
 * An alert that says a monitored device has stopped responding on the network.
 *
 * <p>This is a specific kind of {@link Alert}. It gets the ID, message,
 * timestamp and acknowledgment features from that class, and adds one more
 * piece of information: the IP address of the device that went offline.
 *
 * <p>Two things are always the same for this kind of alert, so you never have
 * to supply them: its type is {@link AlertType#DEVICE_OFFLINE} and its severity
 * is {@link AlertSeverity#WARNING}.
 */
public class DeviceOfflineAlert extends Alert {

    private final IPAddress ipAddress;

    /**
     * Creates a new alert for a device that has just been found to be offline.
     *
     * <p>A random ID and a default message containing the IP address are
     * generated for you, and the alert starts out as not acknowledged.
     *
     * <p>This constructor does not check the IP address. If you pass
     * {@code null}, the alert is still created, and its message will say that
     * the device with IP "null" is offline.
     *
     * @param ipAddress the IP address of the device that stopped responding
     * @param timestamp when the device was found to be offline; if you pass
     *                  {@code null}, the current time is used
     */
    public DeviceOfflineAlert(IPAddress ipAddress, Instant timestamp) {
        super(AlertType.DEVICE_OFFLINE, AlertSeverity.WARNING,
                "Device with IP " + ipAddress + " is offline or unresponsive",
                timestamp);
        this.ipAddress = ipAddress;
    }

    /**
     * Creates an offline alert where you supply the details yourself.
     *
     * <p>This is useful for rebuilding an alert that already exists, for
     * example one loaded from storage, so that it keeps its original ID,
     * message and acknowledgment status.
     *
     * @param id           the identifier for this alert; must not be {@code null}
     * @param ipAddress    the IP address of the device that stopped responding;
     *                     this constructor does not check it for {@code null}
     * @param message      your own description of what happened; must not be
     *                     {@code null}
     * @param timestamp    when the device was found to be offline; if you pass
     *                     {@code null}, the current time is used
     * @param acknowledged {@code true} if the alert has already been
     *                     acknowledged, {@code false} if it has not
     * @throws NullPointerException if {@code id} or {@code message} is
     *                              {@code null}
     */
    public DeviceOfflineAlert(String id, IPAddress ipAddress, String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.DEVICE_OFFLINE, AlertSeverity.WARNING, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
    }

    /**
     * Gets the IP address of the device that went offline.
     *
     * <p>Use this to find out which device the alert is about, without having
     * to read it out of the message text.
     *
     * @return the IP address given when the alert was created, which is
     *         {@code null} if {@code null} was given
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }
}
