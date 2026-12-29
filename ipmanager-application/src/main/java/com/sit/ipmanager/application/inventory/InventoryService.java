package com.sit.ipmanager.application.inventory;

import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DeviceStatus;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.DeviceRepository;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Handles the device inventory for monitored networks.
 *
 * <p>This service is responsible for registering new devices, updating
 * information about devices that are already known, and keeping track of
 * whether devices are currently online or offline.
 *
 * <p>It also provides methods for retrieving devices within a specific subnet,
 * finding all currently active devices, and checking the total number of
 * registered devices.
 */
public class InventoryService {

    private final DeviceRepository deviceRepository;

    /**
     * Creates an inventory service using the provided device repository.
     *
     * <p>The repository is used to find existing devices, save updated device
     * information, and retrieve the current inventory.
     *
     * @param deviceRepository the repository used to store and retrieve devices
     * @throws NullPointerException if the provided repository is null
     */
    public InventoryService(DeviceRepository deviceRepository) {
        this.deviceRepository = Objects.requireNonNull(deviceRepository, "deviceRepository must not be null");
    }

    /**
     * Registers a new device or updates an existing device when it is detected
     * on the network.
     *
     * <p>The service first searches for a device using its MAC address. If the
     * device already exists, its status is changed to {@code ONLINE} and its
     * last-seen time is updated. Otherwise, a new online device is created
     * using the supplied IP address, MAC address, and hostname.
     *
     * <p>In both cases, the device is saved to the repository before being
     * returned.
     *
     * @param ip the IP address of the detected device
     * @param mac the MAC address used to identify the device
     * @param hostname the hostname of the device
     * @return the newly created or updated device
     */
    public Device registerOrUpdate(IPAddress ip, MacAddress mac, String hostname) {
        Optional<Device> existing = deviceRepository.findByMac(mac);
        if (existing.isPresent()) {
            Device device = existing.get();
            device.setStatus(DeviceStatus.ONLINE);
            device.setLastSeen(Instant.now());
            deviceRepository.save(device);
            return device;
        } else {
            Device newDevice = new Device(ip, mac, hostname, DeviceStatus.ONLINE, Instant.now());
            deviceRepository.save(newDevice);
            return newDevice;
        }
    }

    /**
     * Marks a registered device as offline using its MAC address.
     *
     * <p>If a matching device is found, its status is changed to
     * {@code OFFLINE} and the updated device is saved. If no device with the
     * given MAC address exists, no changes are made.
     *
     * @param mac the MAC address of the device to mark as offline
     */
    public void markOffline(MacAddress mac) {
        deviceRepository.findByMac(mac).ifPresent(device -> {
            device.setStatus(DeviceStatus.OFFLINE);
            deviceRepository.save(device);
        });
    }

    /**
     * Retrieves all registered devices whose IP addresses belong to the
     * specified subnet.
     *
     * <p>If the supplied subnet is null, an empty list is returned. Otherwise,
     * the service checks each registered device and includes only those whose
     * IP addresses are contained within the subnet.
     *
     * @param subnet the subnet used to filter the device inventory
     * @return a list of devices within the subnet, or an empty list if the
     *         subnet is null or no devices match
     */
    public List<Device> getDevicesInSubnet(Subnet subnet) {
        if (subnet == null) return Collections.emptyList();
        return deviceRepository.findAll().stream()
                .filter(d -> subnet.contains(d.getIpAddress()))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all devices that are currently marked as online.
     *
     * <p>The method checks the complete device inventory and returns only
     * devices whose status is {@code ONLINE}.
     *
     * @return a list of currently online devices
     */
    public List<Device> getActiveDevices() {
        return deviceRepository.findAll().stream()
                .filter(d -> d.getStatus() == DeviceStatus.ONLINE)
                .collect(Collectors.toList());
    }

    /**
     * Gets the total number of devices registered in the inventory.
     *
     * @return the total number of devices stored in the repository
     */
    public long getTotalDeviceCount() {
        return deviceRepository.findAll().size();
    }
}
