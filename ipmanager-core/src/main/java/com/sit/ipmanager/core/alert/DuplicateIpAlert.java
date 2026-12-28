package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Instant;

/**
 * Alert raised when more than one network interface (MAC address) claims the
 * same IP address at the same time.
 *
 * <p>This subclass of {@link Alert} always uses {@link AlertType#DUPLICATE_IP}
 * and {@link AlertSeverity#CRITICAL}, and stores the conflicting
 * {@link IPAddress} along with both {@link MacAddress} values involved in the
 * collision.
 */
public class DuplicateIpAlert extends Alert {

    private final IPAddress ipAddress;
    private final MacAddress firstMac;
    private final MacAddress secondMac;

    /**
     * Creates a new unacknowledged duplicate-IP alert with a default message
     * listing the IP address and both conflicting MAC addresses.
     *
     * @param ipAddress the IP address claimed by multiple devices
     * @param firstMac the first MAC address observed using {@code ipAddress}
     * @param secondMac the second MAC address observed using {@code ipAddress}
     * @param timestamp when the conflict was detected, or {@code null} to use the current time
     */
    public DuplicateIpAlert(IPAddress ipAddress, MacAddress firstMac, MacAddress secondMac, Instant timestamp) {
        super(AlertType.DUPLICATE_IP, AlertSeverity.CRITICAL,
                "Duplicate IP detected for " + ipAddress + " between MAC " + firstMac + " and " + secondMac,
                timestamp);
        this.ipAddress = ipAddress;
        this.firstMac = firstMac;
        this.secondMac = secondMac;
    }

    /**
     * Creates a duplicate-IP alert with explicit identity, custom message text,
     * and acknowledgment state, typically used when reloading a stored alert.
     *
     * @param id unique identifier for this alert
     * @param ipAddress the IP address claimed by multiple devices
     * @param firstMac the first MAC address observed using {@code ipAddress}
     * @param secondMac the second MAC address observed using {@code ipAddress}
     * @param message custom human-readable description of the conflict
     * @param timestamp when the conflict was detected, or {@code null} to use the current time
     * @param acknowledged whether the alert has already been reviewed and acknowledged
     */
    public DuplicateIpAlert(String id, IPAddress ipAddress, MacAddress firstMac, MacAddress secondMac,
                            String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.DUPLICATE_IP, AlertSeverity.CRITICAL, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
        this.firstMac = firstMac;
        this.secondMac = secondMac;
    }

    /**
     * Returns the IP address involved in the duplicate-IP conflict.
     *
     * @return the conflicting {@link IPAddress}
     */
    public IPAddress getIpAddress() {
        return ipAddress;
    }

    /**
     * Returns the first MAC address recorded for this conflict.
     *
     * @return the first {@link MacAddress}
     */
    public MacAddress getFirstMac() {
        return firstMac;
    }

    /**
     * Returns the second MAC address recorded for this conflict.
     *
     * @return the second {@link MacAddress}
     */
    public MacAddress getSecondMac() {
        return secondMac;
    }
}
