package com.sit.ipmanager.application.detection;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.alert.DuplicateIpAlert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.Detector;

import java.time.Instant;
import java.util.*;

/**
 * Scans active network hosts to find IP collisions where multiple MAC addresses
 * claim the exact same IP address.
 */
public class DuplicateIpDetector implements Detector {

    @Override
    public List<Alert> detect(List<Device> activeDevices) {
        if (activeDevices == null || activeDevices.isEmpty()) {
            return Collections.emptyList();
        }

        Map<IPAddress, MacAddress> observed = new HashMap<>();
        List<Alert> alerts = new ArrayList<>();

        for (Device device : activeDevices) {
            IPAddress ip = device.getIpAddress();
            MacAddress mac = device.getMacAddress();

            if (observed.containsKey(ip)) {
                MacAddress previousMac = observed.get(ip);
                if (!previousMac.equals(mac)) {
                    alerts.add(new DuplicateIpAlert(ip, previousMac, mac, Instant.now()));
                }
            } else {
                observed.put(ip, mac);
            }
        }
        return alerts;
    }
}
