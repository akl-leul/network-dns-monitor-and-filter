package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.port.DeviceRepository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe concurrent in-memory repository implementing host device persistence.
 */
public class InMemoryDeviceRepository implements DeviceRepository {

    private final Map<MacAddress, Device> storage = new ConcurrentHashMap<>();

    @Override
    public void save(Device device) {
        if (device != null) {
            storage.put(device.getMacAddress(), device);
        }
    }

    @Override
    public Optional<Device> findByMac(MacAddress mac) {
        if (mac == null) return Optional.empty();
        return Optional.ofNullable(storage.get(mac));
    }

    @Override
    public Optional<Device> findByIp(IPAddress ip) {
        if (ip == null) return Optional.empty();
        return storage.values().stream()
                .filter(d -> ip.equals(d.getIpAddress()))
                .findFirst();
    }

    @Override
    public List<Device> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteByMac(MacAddress mac) {
        if (mac == null) return false;
        return storage.remove(mac) != null;
    }
}
