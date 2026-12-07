package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import java.time.Instant;

/** Alert raised when a monitored device stops responding. */
public class DeviceOfflineAlert extends Alert {

    private final IPAddress ipAddress;

    public DeviceOfflineAlert(IPAddress ipAddress, Instant timestamp) {
        super(AlertType.DEVICE_OFFLINE, AlertSeverity.WARNING,
                "Device with IP " + ipAddress + " is offline or unresponsive",
                timestamp);
        this.ipAddress = ipAddress;
    }

    public DeviceOfflineAlert(String id, IPAddress ipAddress, String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.DEVICE_OFFLINE, AlertSeverity.WARNING, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
    }

    public IPAddress getIpAddress() {
        return ipAddress;
    }
}
