package com.sit.ipmanager.application.scan;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.DiscoveryStrategy;
import java.util.List;

/** Test double returning a fixed list of discovered hosts. */
public class FakeDiscoveryStrategy implements DiscoveryStrategy {

    private final List<DiscoveredHost> hosts;

    public FakeDiscoveryStrategy(List<DiscoveredHost> hosts) {
        this.hosts = hosts != null ? List.copyOf(hosts) : List.of();
    }

    @Override
    public List<DiscoveredHost> discover(Subnet subnet) {
        return hosts;
    }
}
