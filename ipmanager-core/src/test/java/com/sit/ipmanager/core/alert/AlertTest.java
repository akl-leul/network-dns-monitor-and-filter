package com.sit.ipmanager.core.alert;

import com.sit.ipmanager.core.model.*;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class AlertTest {

    @Test
    void duplicateIpAlertPopulatesFieldsAndAcknowledges() {
        IPAddress ip = IPAddress.parse("192.168.1.50");
        MacAddress mac1 = MacAddress.parse("00:11:22:33:44:55");
        MacAddress mac2 = MacAddress.parse("AA:BB:CC:DD:EE:FF");
        DuplicateIpAlert alert = new DuplicateIpAlert(ip, mac1, mac2, Instant.now());

        assertEquals(AlertType.DUPLICATE_IP, alert.getType());
        assertEquals(AlertSeverity.CRITICAL, alert.getSeverity());
        assertFalse(alert.isAcknowledged());
        alert.acknowledge();
        assertTrue(alert.isAcknowledged());
    }

    @Test
    void unknownAndOfflineAlertsExposeContext() {
        IPAddress ip = IPAddress.parse("192.168.1.60");
        MacAddress mac = MacAddress.parse("00:1A:2B:3C:4D:5E");
        UnknownDeviceAlert unknown = new UnknownDeviceAlert(ip, mac, Instant.now());
        DeviceOfflineAlert offline = new DeviceOfflineAlert(ip, Instant.now());

        assertEquals(AlertType.UNKNOWN_DEVICE, unknown.getType());
        assertEquals(mac, unknown.getMacAddress());
        assertEquals(AlertType.DEVICE_OFFLINE, offline.getType());
        assertEquals(ip, offline.getIpAddress());
    }
}
