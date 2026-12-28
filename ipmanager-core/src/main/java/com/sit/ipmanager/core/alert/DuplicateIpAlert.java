```java
package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Instant;

/**
 * Represents an alert that is created when two or more network devices
 * are detected using the same IP address at the same time.
 *
 * <p>Normally, every device on a network should have a unique IP address
 * so that data can be sent to the correct destination. When multiple
 * devices use the same IP address, a duplicate IP conflict occurs.
 * This can lead to communication problems because the network may
 * have difficulty identifying the correct device.
 *
 * <p>This class extends {@link Alert} and stores the IP address involved
 * in the conflict, together with the MAC addresses of the two devices
 * that are using that address.
 *
 * <p>Every alert created by this class automatically has the type
 * {@link AlertType#DUPLICATE_IP} and the severity level
 * {@link AlertSeverity#CRITICAL}, indicating that the problem is serious
 * and needs attention.
 */
public class DuplicateIpAlert extends Alert {

    private final IPAddress ipAddress;
    private final MacAddress firstMac;
    private final MacAddress secondMac;

    /**
     * Creates a new alert when two network devices are detected using
     * the same IP address.
     *
     * <p>The alert automatically receives the DUPLICATE_IP type and
     * CRITICAL severity level. It also creates a default message that
     * includes the conflicting IP address and both MAC addresses.
     * This helps users quickly understand which devices are involved
     * in the conflict.
     *
     * <p>The alert starts as unacknowledged. If no timestamp is provided,
     * the current date and time are used automatically.
     *
     * @param ipAddress the IP address that is being used by multiple devices
     * @param firstMac the MAC address of the first device detected using
     *                 the conflicting IP address
     * @param secondMac the MAC address of the second device detected using
     *                  the same IP address
     * @param timestamp the date and time when the conflict was detected;
     *                  if null, the current date and time will be used
     */
    public DuplicateIpAlert(IPAddress ipAddress, MacAddress firstMac, MacAddress secondMac, Instant timestamp) {
        super(AlertType.DUPLICATE_IP, AlertSeverity.CRITICAL,
                "Duplicate IP detected for " + ipAddress + " between MAC " + firstMac + " and " + secondMac,
                timestamp);
        this.ipAddress = ipAddress;
        this.firstMac =
