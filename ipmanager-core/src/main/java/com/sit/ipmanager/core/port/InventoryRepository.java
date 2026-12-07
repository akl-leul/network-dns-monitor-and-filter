package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.RegisteredDevice;
import java.util.Optional;

/** Port for persisting and retrieving authorized {@link RegisteredDevice} entries. */
public interface InventoryRepository extends Repository<RegisteredDevice, String> {
    Optional<RegisteredDevice> findByMac(MacAddress macAddress);
}
