package com.sit.ipmanager.application.detection;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.alert.UnknownDeviceAlert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.Detector;

import java.time.Instant;
import java.util.*;

/**
 * Checks discovered network devices to determine whether they are authorized
 * to connect to the network.
 *
 * <p>The detector keeps a collection of approved MAC addresses. When it scans
 * active devices, it compares each device's MAC address with this collection.
 * If a device's MAC address is not found, an alert is created to identify it
 * as an unknown device.</p>
 *
 * <p>New MAC addresses can be added to the authorized collection using the
 * {@link #authorize(MacAddress)} method.</p>
 */
public class UnknownDeviceDetector implements Detector {

    /**
     * Stores the MAC addresses of devices that are allowed on the network.
     */
    private final Set<MacAddress> authorizedMacs = new HashSet<>();

    /**
     * Creates a detector and initializes its list of authorized MAC addresses.
     *
     * <p>If a collection of known hosts is provided, all its MAC addresses
     * are added to the authorized list. If the collection is null, the
     * authorized list starts empty.</p>
     *
     * @param knownHosts collection of MAC addresses belonging to known
     *                   and authorized network devices
     */
    public UnknownDeviceDetector(Collection<MacAddress> knownHosts) {
        if (knownHosts != null) {
            authorizedMacs.addAll(knownHosts);
        }
    }

    /**
     * Adds a MAC address to the list of authorized network devices.
     *
     * <p>If the provided MAC address is null, no changes are made.</p>
     *
     * @param mac MAC address of the device to authorize
     */
    public void authorize(MacAddress mac) {
        if (mac != null) {
            authorizedMacs.add(mac);
        }
    }

    /**
     * Checks whether a MAC address belongs to an authorized device.
     *
     * <p>A MAC address is considered authorized if it is not null and exists
     * in the collection of approved MAC addresses.</p>
     *
     * @param mac MAC address to check
     * @return true if the MAC address is authorized; false otherwise
     */
    public boolean isAuthorized(MacAddress mac) {
        return mac != null && authorizedMacs.contains(mac);
    }

    /**
     * Checks the active network devices and creates alerts for devices
     * whose MAC addresses are not in the authorized list.
     *
     * <p>Each unknown device generates an {@link UnknownDeviceAlert} containing
     * its IP address, MAC address, and the time the alert was created.
     * If the provided device list is null or empty, an empty list is returned.</p>
     *
     * @param activeDevices list of devices currently detected on the network
     * @return list of alerts for devices that are not authorized
     */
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
