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
 * Evaluates tracked network devices and raises {@link DeviceOfflineAlert} when
 * a device is marked offline or has not been seen within the configured timeout.
 */
public class AvailabilityDetector implements Detector {

    private final Duration offlineThreshold;
    private final Clock clock;

    public AvailabilityDetector(Duration offlineThreshold, Clock clock) {
        this.offlineThreshold = Objects.requireNonNull(offlineThreshold, "offlineThreshold must not be null");
        if (offlineThreshold.isNegative() || offlineThreshold.isZero()) {
            throw new IllegalArgumentException("offlineThreshold must be positive");
        }
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public AvailabilityDetector(Duration offlineThreshold) {
        this(offlineThreshold, Clock.systemUTC());
    }

    public AvailabilityDetector() {
        this(Duration.ofMinutes(5), Clock.systemUTC());
    }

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

    public Duration getOfflineThreshold() {
        return offlineThreshold;
    }
}
