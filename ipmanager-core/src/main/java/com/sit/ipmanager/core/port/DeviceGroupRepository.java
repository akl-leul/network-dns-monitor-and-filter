package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DeviceGroup;

/** Port for persisting and retrieving {@link DeviceGroup} definitions. */
public interface DeviceGroupRepository extends Repository<DeviceGroup, String> {
}
