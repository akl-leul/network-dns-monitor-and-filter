package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Instant;

/** Alert raised when multiple MAC addresses claim the same IP address. */
public class DuplicateIpAlert extends Alert {

    private final IPAddress ipAddress;
    private final MacAddress firstMac;
    private final MacAddress secondMac;

    public DuplicateIpAlert(IPAddress ipAddress, MacAddress firstMac, MacAddress secondMac, Instant timestamp) {
        super(AlertType.DUPLICATE_IP, AlertSeverity.CRITICAL,
                "Duplicate IP detected for " + ipAddress + " between MAC " + firstMac + " and " + secondMac,
                timestamp);
        this.ipAddress = ipAddress;
        this.firstMac = firstMac;
        this.secondMac = secondMac;
    }

    public DuplicateIpAlert(String id, IPAddress ipAddress, MacAddress firstMac, MacAddress secondMac,
                            String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.DUPLICATE_IP, AlertSeverity.CRITICAL, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
        this.firstMac = firstMac;
        this.secondMac = secondMac;
    }

    public IPAddress getIpAddress() {
        return ipAddress;
    }

    public MacAddress getFirstMac() {
        return firstMac;
    }

    public MacAddress getSecondMac() {
        return secondMac;
    }
}
