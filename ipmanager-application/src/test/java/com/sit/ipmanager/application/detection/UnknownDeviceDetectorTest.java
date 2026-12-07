package com.sit.ipmanager.application.detection;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class UnknownDeviceDetectorTest {

    @Test
    void flagsUnauthorizedMacAndStopsFlaggingAfterAuthorization() {
        MacAddress known = MacAddress.parse("00:1A:2B:3C:4D:5E");
        MacAddress unknown = MacAddress.parse("AA:BB:CC:DD:EE:FF");
        UnknownDeviceDetector detector = new UnknownDeviceDetector(List.of(known));

        Device d1 = new Device(IPAddress.parse("192.168.1.10"), known, "admin");
        Device d2 = new Device(IPAddress.parse("192.168.1.99"), unknown, "guest");

        List<Alert> alerts = detector.detect(List.of(d1, d2));
        assertEquals(1, alerts.size());

        detector.authorize(unknown);
        assertTrue(detector.detect(List.of(d1, d2)).isEmpty());
    }
}
