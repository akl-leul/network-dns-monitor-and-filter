package com.sit.ipmanager.application.detection;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.alert.UnknownDeviceAlert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.Detector;

import java.time.Instant;
import java.util.*;

/**
 * Compares discovered network devices against an authorized known-MAC whitelist,
 * generating alerts for uncatalogued/rogue devices.
 */
public class UnknownDeviceDetector implements Detector {

    private final Set<MacAddress> authorizedMacs = new HashSet<>();

    public UnknownDeviceDetector(Collection<MacAddress> knownHosts) {
        if (knownHosts != null) {
            authorizedMacs.addAll(knownHosts);
        }
    }

    public void authorize(MacAddress mac) {
        if (mac != null) {
            authorizedMacs.add(mac);
        }
    }

    public boolean isAuthorized(MacAddress mac) {
        return mac != null && authorizedMacs.contains(mac);
    }

    @Override
    public List<Alert> detect(List<Device> activeDevices) {
        if (activeDevices == null || activeDevices.isEmpty()) {
            return Collections.emptyList();
        }

        List<Alert> alerts = new ArrayList<>();
        for (Device device : activeDevices) {
            if (!isAuthorized(device.getMacAddress())) {
                alerts.add(new UnknownDeviceAlert(device.getIpAddress(), device.getMacAddress(), Instant.now()));
            }
        }
        return alerts;
    }
}
