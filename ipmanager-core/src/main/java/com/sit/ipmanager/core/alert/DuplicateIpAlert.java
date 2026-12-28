package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Instant;

/**
 * An alert that says two network devices are using the same IP address.
 *
 * <p>Every device on a network should have its own IP address so that data
 * reaches the right place. When two devices share one, they can have
 * trouble communicating.
 *
 * <p>This is a specific kind of {@link Alert}. It also stores the shared IP
 * address and the MAC addresses of the two devices. Its type is always
 * {@link AlertType#DUPLICATE_IP} and its severity is always
 * {@link AlertSeverity#CRITICAL}.
 */
public class DuplicateIpAlert extends Alert {

    private final IPAddress ipAddress;
    private final MacAddress firstMac;
    private final MacAddress secondMac;

    /**
     * Creates a new alert for an IP address conflict that was just detected.
     *
     * <p>A random ID and a default message naming the IP address and both MAC
     * addresses are generated for you. The alert starts out as not
     * acknowledged. The IP and MAC addresses are not checked, so a
     * {@code null} value appears as "null" in the message.
     *
     * @param ipAddress the IP address that both devices are using
     * @param firstMac  the MAC address of the first device
     * @param secondMac the MAC address of the second device
     * @param timestamp when the conflict was detected; if you pass
     *                  {@code null}, the current time is used
     */
    public DuplicateIpAlert(IPAddress ipAddress, MacAddress firstMac, MacAddress secondMac, Instant timestamp) {
        super(AlertType.DUPLICATE_IP, AlertSeverity.CRITICAL,
                "Duplicate IP detected for " + ipAddress + " between MAC " + firstMac + " and " + secondMac,
                timestamp);
        this.ipAddress = ipAddress;
