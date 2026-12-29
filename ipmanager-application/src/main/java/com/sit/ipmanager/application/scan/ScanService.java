package com.sit.ipmanager.application.scan;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.DiscoveryStrategy;
import com.sit.ipmanager.core.port.ScanListener;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Handles network scanning for a specified subnet and keeps listeners informed
 * about the progress and results of each scan.
 *
 * <p>This service uses a {@link DiscoveryStrategy} to find reachable hosts
 * within a subnet. Whenever a scan starts, a host is discovered, or the scan
 * finishes, the service notifies all registered {@link ScanListener} instances.
 *
 * <p>After the scan is complete, the discovered hosts are returned as an
 * unmodifiable list so that callers cannot directly change the returned list.
 */
public class ScanService {

    private final DiscoveryStrategy discoveryStrategy;
    private final List<ScanListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Creates a scan service using the discovery strategy responsible for
     * finding hosts on the network.
     *
     * @param discoveryStrategy the strategy used to scan a subnet and discover hosts
     * @throws NullPointerException if the discovery strategy is null
     */
    public ScanService(DiscoveryStrategy discoveryStrategy) {
        this.discoveryStrategy = Objects.requireNonNull(discoveryStrategy, "discoveryStrategy must not be null");
    }

    /**
     * Registers a listener to receive notifications about scanning activities.
     *
     * <p>The listener will be notified when a scan starts, when hosts are
     * discovered, and when the scan is completed. If the supplied listener
     * is null, it is ignored.
     *
     * @param listener the listener to register for scan events
     */
    public void addListener(ScanListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /**
     * Removes a listener from the list of registered scan listeners.
     *
     * <p>The removed listener will no longer receive notifications from
     * future scan events.
     *
     * @param listener the listener to remove
     */
    public void removeListener(ScanListener listener) {
        listeners.remove(listener);
    }

    /**
     * Executes a scan on the specified subnet and returns the hosts discovered.
     *
     * <p>The method first notifies listeners that the scan has started.
     * It then uses the configured discovery strategy to find reachable hosts.
     * Each discovered host is reported to the registered listeners before
     * a final notification indicates that the scan has completed.
     *
     * <p>The returned list cannot be modified through the returned reference.
     *
     * @param subnet the subnet to scan for reachable hosts
     * @return an unmodifiable list containing the hosts discovered during the scan
     * @throws NullPointerException if the subnet is null
     */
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
