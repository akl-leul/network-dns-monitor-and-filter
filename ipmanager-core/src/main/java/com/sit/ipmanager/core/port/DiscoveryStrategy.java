package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;
import java.util.List;

/** Strategy interface for scanning subnets to detect active hosts. */
public interface DiscoveryStrategy {
    List<DiscoveredHost> scan(Subnet subnet);
}
