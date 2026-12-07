package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DeviceConsent;
import com.sit.ipmanager.core.model.MacAddress;
import java.util.Optional;

/** Port for persisting and querying {@link DeviceConsent} records. */
public interface ConsentRepository extends Repository<DeviceConsent, String> {
    Optional<DeviceConsent> findByMac(MacAddress macAddress);
}
