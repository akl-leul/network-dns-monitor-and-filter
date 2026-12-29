package com.sit.ipmanager.application.detection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.alert.DeviceOfflineAlert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DeviceStatus;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Tests the behavior of {@link AvailabilityDetector}, including how it
 * identifies devices that have not been seen within the allowed time.
 */
class AvailabilityDetectorTest {

    /**
     * Checks that a device whose last-seen time exceeds the offline threshold
     * receives an offline alert, while a recently seen device remains online.
     *
     * Uses a fixed clock so the test produces the same results every time.
     */
    @Test
    void raisesOfflineAlertForTimedOutDeviceAndKeepsRecentDeviceOnline() {
        Instant now = Instant.parse("2026-12-04T12:00:00Z");
        Clock fixedClock = Clock.fixed(now, ZoneOffset.UTC);
        AvailabilityDetector detector = new AvailabilityDetector(Duration.ofMinutes(5), fixedClock);

        Device recent = new Device(
                IPAddress.parse("192.168.1.10"),
                MacAddress.parse("AA:BB:CC:DD:EE:01"),
                "recent-pc",
                DeviceStatus.ONLINE,
                now.minus(Duration.ofMinutes(2)));
        Device stale = new Device(
                IPAddress.parse("192.168.1.11"),
                MacAddress.parse("AA:BB:CC:DD:EE:02"),
                "stale-pc",
                DeviceStatus.ONLINE,
                now.minus(Duration.ofMinutes(6)));

        List<Alert> alerts = detector.detect(List.of(recent, stale));

        assertEquals(1, alerts.size());
        DeviceOfflineAlert alert = assertInstanceOf(DeviceOfflineAlert.class, alerts.get(0));
        assertEquals(IPAddress.parse("192.168.1.11"), alert.getIpAddress());
        assertEquals(DeviceStatus.ONLINE, recent.getStatus());
        assertEquals(DeviceStatus.OFFLINE, stale.getStatus());
    }

    /**
     * Checks that the detector does not accept a zero or negative offline
     * threshold and that its default threshold is five minutes.
     */
    @Test
    void rejectsNonPositiveThreshold() {
        assertThrows(IllegalArgumentException.class, () -> new AvailabilityDetector(Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> new AvailabilityDetector(Duration.ofSeconds(-10)));
        assertTrue(new AvailabilityDetector().getOfflineThreshold().equals(Duration.ofMinutes(5)));
    }
}
