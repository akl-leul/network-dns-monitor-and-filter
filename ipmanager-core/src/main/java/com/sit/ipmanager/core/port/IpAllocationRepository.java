package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.IpAllocation;
import java.util.List;
import java.util.Optional;

/** Port for persisting and retrieving {@link IpAllocation} records. */
public interface IpAllocationRepository {
    void save(IpAllocation allocation);
    Optional<IpAllocation> findByIp(IPAddress ipAddress);
    List<IpAllocation> findAll();
    boolean deleteByIp(IPAddress ipAddress);
}
