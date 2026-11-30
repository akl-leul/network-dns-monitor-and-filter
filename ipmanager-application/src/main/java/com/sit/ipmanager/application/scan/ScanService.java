package com.sit.ipmanager.application.scan;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.DiscoveryStrategy;
import com.sit.ipmanager.core.port.ScanListener;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Coordinates subnet scanning via DiscoveryStrategy, notifying registered ScanListeners
 * and maintaining an active snapshot of reachable hosts.
 */
public class ScanService {

    private final DiscoveryStrategy discoveryStrategy;
    private final List<ScanListener> listeners = new CopyOnWriteArrayList<>();

    public ScanService(DiscoveryStrategy discoveryStrategy) {
        this.discoveryStrategy = Objects.requireNonNull(discoveryStrategy, "discoveryStrategy must not be null");
    }

    public void addListener(ScanListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(ScanListener listener) {
        listeners.remove(listener);
    }

    public List<DiscoveredHost> executeScan(Subnet subnet) {
        Objects.requireNonNull(subnet, "subnet must not be null");
        listeners.forEach(l -> l.onScanStarted(subnet));

        List<DiscoveredHost> discovered = discoveryStrategy.scan(subnet);
        for (DiscoveredHost host : discovered) {
            listeners.forEach(l -> l.onHostDiscovered(host));
        }

        listeners.forEach(l -> l.onScanCompleted(subnet, discovered.size()));
        return Collections.unmodifiableList(discovered);
    }
}
