package com.sit.ipmanager.application.monitoring;

import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.application.scan.ScanService;
import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DiscoveredHost;
import com.sit.ipmanager.core.model.Subnet;
import com.sit.ipmanager.core.port.Detector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Orchestrates end-to-end monitoring cycles: scanning a subnet, updating device inventory,
 * evaluating all registered {@link Detector} instances, and notifying {@link MonitoringListener}s.
 */
public class MonitoringService {

    public record CycleSummary(Subnet subnet, List<Device> devicesInSubnet, List<Alert> alerts) {}

    private final ScanService scanService;
    private final InventoryService inventoryService;
    private final List<Detector> detectors;
    private final List<MonitoringListener> listeners = new CopyOnWriteArrayList<>();

    public MonitoringService(ScanService scanService, InventoryService inventoryService, List<Detector> detectors) {
        this.scanService = Objects.requireNonNull(scanService, "scanService must not be null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
        this.detectors = detectors != null ? List.copyOf(detectors) : Collections.emptyList();
    }

    public void addListener(MonitoringListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(MonitoringListener listener) {
        listeners.remove(listener);
    }

    public CycleSummary runMonitoringCycle(Subnet subnet) {
        Objects.requireNonNull(subnet, "subnet must not be null");
        listeners.forEach(l -> l.onCycleStarted(subnet));

        List<DiscoveredHost> discoveredHosts = scanService.executeScan(subnet);
        for (DiscoveredHost host : discoveredHosts) {
            if (host.macAddress() != null) {
                Device updated = inventoryService.registerOrUpdate(
                        host.ipAddress(),
                        host.macAddress(),
                        host.hostname()
                );
                listeners.forEach(l -> l.onDeviceUpdated(updated));
            }
        }

        List<Device> subnetDevices = inventoryService.getDevicesInSubnet(subnet);
        List<Alert> cycleAlerts = evaluateDetectors(subnetDevices);

        if (!cycleAlerts.isEmpty()) {
            listeners.forEach(l -> l.onAlertsRaised(cycleAlerts));
        }

        int activeCount = (int) subnetDevices.stream()
                .filter(d -> d.getStatus() == com.sit.ipmanager.core.model.DeviceStatus.ONLINE)
                .count();
        listeners.forEach(l -> l.onCycleCompleted(subnet, activeCount, cycleAlerts.size()));

        return new CycleSummary(subnet, List.copyOf(subnetDevices), List.copyOf(cycleAlerts));
    }

    public List<Alert> evaluateDetectors(List<Device> devices) {
        if (devices == null || devices.isEmpty()) {
            return Collections.emptyList();
        }
        List<Alert> allAlerts = new ArrayList<>();
        for (Detector detector : detectors) {
            allAlerts.addAll(detector.detect(devices));
        }
        return allAlerts;
    }
}
