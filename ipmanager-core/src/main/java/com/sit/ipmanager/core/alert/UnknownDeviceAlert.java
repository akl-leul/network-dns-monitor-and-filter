package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.AlertSeverity;
import com.sit.ipmanager.core.model.AlertType;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Instant;

/** Alert raised when an uncatalogued or unauthorized host appears on the network. */
public class UnknownDeviceAlert extends Alert {

    private final IPAddress ipAddress;
    private final MacAddress macAddress;

    public UnknownDeviceAlert(IPAddress ipAddress, MacAddress macAddress, Instant timestamp) {
        super(AlertType.UNKNOWN_DEVICE, AlertSeverity.WARNING,
                "Unknown device discovered with IP " + ipAddress + " and MAC " + macAddress,
                timestamp);
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
    }

    public UnknownDeviceAlert(String id, IPAddress ipAddress, MacAddress macAddress,
                              String message, Instant timestamp, boolean acknowledged) {
        super(id, AlertType.UNKNOWN_DEVICE, AlertSeverity.WARNING, message, timestamp, acknowledged);
        this.ipAddress = ipAddress;
        this.macAddress = macAddress;
    }

    public IPAddress getIpAddress() {
        return ipAddress;
    }

    public MacAddress getMacAddress() {
        return macAddress;
    }
}
