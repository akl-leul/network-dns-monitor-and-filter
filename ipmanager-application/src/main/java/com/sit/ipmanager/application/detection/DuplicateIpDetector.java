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
 * Checks active network devices for duplicate IP addresses.
 *
 * A duplicate IP situation happens when two or more devices use the
 * same IP address but have different MAC addresses. Since each device
 * should have its own network identity, this may indicate an IP conflict
 * on the network.
 *
 * The detector keeps track of the first MAC address found for each IP
 * address. If another device is found using the same IP address with
 * a different MAC address, a DuplicateIpAlert is created.
 *
 * This class implements the Detector interface and returns all detected
 * IP conflicts as a list of alerts.
 */
public class DuplicateIpDetector implements Detector {

    /**
     * Checks the supplied devices and identifies IP addresses that are
     * being used by different MAC addresses.
     *
     * The method goes through the device list and records the first
     * MAC address associated with each IP address. When the same IP
     * address appears again with a different MAC address, it creates
     * a DuplicateIpAlert containing the conflicting addresses and
     * the time the conflict was detected.
     *
     * If the device list is null or empty, an empty list is returned.
     *
     * @param activeDevices list of network devices to check for duplicate
     *                      IP addresses
     * @return list of alerts describing detected IP address conflicts
     */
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
