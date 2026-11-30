package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;

import java.util.List;
import java.util.Optional;

/** Port for persisting and retrieving monitored network devices. */
public interface DeviceRepository {
    void save(Device device);
    Optional<Device> findByMac(MacAddress mac);
    Optional<Device> findByIp(IPAddress ip);
    List<Device> findAll();
    boolean deleteByMac(MacAddress mac);
}
