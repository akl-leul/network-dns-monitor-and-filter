package com.sit.ipmanager.application.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.alert.DuplicateIpAlert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class DuplicateIpDetectorTest {

    private final DuplicateIpDetector detector = new DuplicateIpDetector();

    @Test
    void returnsEmptyForNullEmptyOrUniqueDevices() {
        assertTrue(detector.detect(null).isEmpty());
        assertTrue(detector.detect(Collections.emptyList()).isEmpty());

        List<Device> unique = List.of(
                new Device(IPAddress.parse("192.168.1.10"), MacAddress.parse("AA:BB:CC:DD:EE:01"), "pc-1"),
                new Device(IPAddress.parse("192.168.1.11"), MacAddress.parse("AA:BB:CC:DD:EE:02"), "pc-2")
        );
        assertTrue(detector.detect(unique).isEmpty());
    }

    @Test
    void raisesDuplicateIpAlertWhenTwoMacsClaimSameIp() {
        IPAddress sharedIp = IPAddress.parse("192.168.1.50");
        MacAddress mac1 = MacAddress.parse("AA:BB:CC:DD:EE:01");
        MacAddress mac2 = MacAddress.parse("AA:BB:CC:DD:EE:02");

        List<Alert> alerts = detector.detect(List.of(
                new Device(sharedIp, mac1, "pc-1"),
                new Device(sharedIp, mac2, "pc-2")
        ));

        assertEquals(1, alerts.size());
        DuplicateIpAlert alert = assertInstanceOf(DuplicateIpAlert.class, alerts.get(0));
        assertEquals(sharedIp, alert.getIpAddress());
        assertEquals(mac1, alert.getFirstMac());
        assertEquals(mac2, alert.getSecondMac());
    }
}
