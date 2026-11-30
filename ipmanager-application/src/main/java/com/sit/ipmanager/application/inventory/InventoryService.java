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
 * Manages host inventory tracking, registration, and status transitions for monitored networks.
 */
public class InventoryService {

    private final DeviceRepository deviceRepository;

    public InventoryService(DeviceRepository deviceRepository) {
        this.deviceRepository = Objects.requireNonNull(deviceRepository, "deviceRepository must not be null");
    }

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

    public void markOffline(MacAddress mac) {
        deviceRepository.findByMac(mac).ifPresent(device -> {
            device.setStatus(DeviceStatus.OFFLINE);
            deviceRepository.save(device);
        });
    }

    public List<Device> getDevicesInSubnet(Subnet subnet) {
        if (subnet == null) return Collections.emptyList();
        return deviceRepository.findAll().stream()
                .filter(d -> subnet.contains(d.getIpAddress()))
                .collect(Collectors.toList());
    }

    public List<Device> getActiveDevices() {
        return deviceRepository.findAll().stream()
                .filter(d -> d.getStatus() == DeviceStatus.ONLINE)
                .collect(Collectors.toList());
    }

    public long getTotalDeviceCount() {
        return deviceRepository.findAll().size();
    }
}
