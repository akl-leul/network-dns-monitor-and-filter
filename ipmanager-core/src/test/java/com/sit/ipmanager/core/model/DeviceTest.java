package com.sit.ipmanager.core.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class DeviceTest {

    @Test
    void createsDeviceWithDefaultsAndUpdatesStatus() {
        Device device = new Device(
                IPAddress.parse("192.168.1.10"),
                MacAddress.parse("00:1a:2b:3c:4d:5e"),
                " lab-pc-01 ");

        assertEquals("lab-pc-01", device.getHostname());
        assertEquals(DeviceStatus.ONLINE, device.getStatus());
        device.setStatus(DeviceStatus.OFFLINE);
        assertEquals(DeviceStatus.OFFLINE, device.getStatus());
        Instant ts = Instant.parse("2026-01-01T00:00:00Z");
        device.setLastSeen(ts);
        assertEquals(ts, device.getLastSeen());
    }
}
