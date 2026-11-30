package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;

/** Callback listener receiving network scan events and discovered hosts. */
public interface ScanListener {
    void onHostDiscovered(DiscoveredHost host);
    default void onScanStarted(Subnet subnet) {}
    default void onScanCompleted(Subnet subnet, int totalFound) {}
}
