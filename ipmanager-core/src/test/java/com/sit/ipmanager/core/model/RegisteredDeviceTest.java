package com.sit.ipmanager.core.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class RegisteredDeviceTest {

    @Test
    void storesAndUpdatesMetadata() {
        RegisteredDevice reg = new RegisteredDevice(
                "reg-1",
                MacAddress.parse("00:1A:2B:3C:4D:5E"),
                IPAddress.parse("192.168.1.15"),
                "pc-15",
                "Alice",
                "CS Lab",
                "Row 2",
                Instant.now());

        assertEquals("pc-15", reg.getHostname());
        assertEquals("Alice", reg.getOwner());
        reg.setDepartment("Engineering");
        assertEquals("Engineering", reg.getDepartment());
    }
}
