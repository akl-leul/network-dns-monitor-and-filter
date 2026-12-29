package com.sit.ipmanager.application.detection;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.alert.DeviceOfflineAlert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DeviceStatus;
import com.sit.ipmanager.core.port.Detector;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Checks whether tracked network devices are still available and reports
 * devices that appear to have gone offline.
 *
 * A device is considered offline if its current status is already marked
 * as OFFLINE or if it has not been detected within the allowed time period.
 * The allowed time period is called the offline threshold.
 *
 * When an offline device is found, its status is updated and a
 * DeviceOfflineAlert is created containing its IP address and the time
 * the detection was performed.
 *
 * This class implements the Detector interface and uses a Clock to
 * determine the current time, making time-based checks easier to test.
 */
public class AvailabilityDetector implements Detector {

    private final Duration offlineThreshold;
    private final Clock clock;

    /**
     * Creates an availability detector with a specified offline threshold
     * and clock.
     *
     * The offline threshold determines how long a device can go without
     * being detected before it is considered offline. The clock provides
     * the current time used when checking devices.
     *
     * @param offlineThreshold maximum allowed time since a device was last seen
     * @param clock clock used to obtain the current time
     * @throws NullPointerException if the threshold or clock is null
     * @throws IllegalArgumentException if the threshold is zero or negative
     */
    public AvailabilityDetector(Duration offlineThreshold, Clock clock) {
        this.offlineThreshold = Objects.requireNonNull(offlineThreshold, "offlineThreshold must not be null");
        if (offlineThreshold.isNegative() || offlineThreshold.isZero()) {
            throw new IllegalArgumentException("offlineThreshold must be positive");
        }
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    /**
     * Creates an availability detector using the system UTC clock.
     *
     * The supplied threshold determines how long a device can remain
     * undetected before it is treated as offline.
     *
     * @param offlineThreshold maximum allowed time since a device was last seen
     */
    public AvailabilityDetector(Duration offlineThreshold) {
        this(offlineThreshold, Clock.systemUTC());
    }

    /**
     * Creates an availability detector with the default settings.
     *
     * The default offline threshold is five minutes, and the system UTC
     * clock is used to check when devices were last seen.
     */
    public AvailabilityDetector() {
        this(Duration.ofMinutes(5), Clock.systemUTC());
    }

    /**
     * Checks the supplied devices and creates alerts for devices that
     * are considered offline.
     *
     * A device is considered offline when its status is already OFFLINE
     * or its last-seen time is earlier than the calculated cutoff time.
     * Devices that are null are skipped. When a device is identified as
     * offline, its status is updated and a DeviceOfflineAlert is added
     * to the result.
     *
     * If the supplied list is null or empty, an empty list is returned.
     *
     * @param activeDevices devices to check for availability
     * @return list of alerts created for devices identified as offline
     */
    @Override
    public List<Alert> detect(List<Device> activeDevices) {
        if (activeDevices == null || activeDevices.isEmpty()) {
            return Collections.emptyList();
        }

        Instant now = clock.instant();
        Instant cutoff = now.minus(offlineThreshold);
        List<Alert> alerts = new ArrayList<>();

        for (Device device : activeDevices) {
            if (device == null) {
                continue;
            }
            boolean timedOut = device.getLastSeen().isBefore(cutoff);
            if (device.getStatus() == DeviceStatus.OFFLINE || timedOut) {
                device.setStatus(DeviceStatus.OFFLINE);
                alerts.add(new DeviceOfflineAlert(device.getIpAddress(), now));
            }
        }
        return alerts;
    }

    /**
     * Returns the time a device is allowed to remain undetected before
     * it is considered offline.
     *
     * @return configured offline threshold
     */
    public Duration getOfflineThreshold() {
        return offlineThreshold;
    }
}
