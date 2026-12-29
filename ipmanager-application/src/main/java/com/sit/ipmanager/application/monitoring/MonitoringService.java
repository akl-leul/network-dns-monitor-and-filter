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
 * Coordinates the complete monitoring process for a network subnet.
 *
 * <p>This service brings together network scanning, device inventory
 * management, and alert detection. During each monitoring cycle, it scans
 * the selected subnet, registers or updates discovered devices, checks the
 * devices using the available detectors, and collects any alerts that are
 * generated.
 *
 * <p>It also notifies registered {@link MonitoringListener} instances about
 * important events throughout the monitoring cycle, allowing other parts of
 * the application to respond to monitoring updates.
 */
public class MonitoringService {

    /**
     * Stores the results of one completed subnet monitoring cycle.
     *
     * <p>The summary contains the subnet that was monitored, the devices
     * found in that subnet, and the alerts generated during the cycle.
     *
     * @param subnet the subnet that was monitored
     * @param devicesInSubnet the devices found in the monitored subnet
     * @param alerts the alerts generated during the monitoring cycle
     */
    public record CycleSummary(Subnet subnet, List<Device> devicesInSubnet, List<Alert> alerts) {}

    private final ScanService scanService;
    private final InventoryService inventoryService;
    private final List<Detector> detectors;
    private final List<MonitoringListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Creates a monitoring service with the components needed to scan networks,
     * manage device information, and detect potential issues.
     *
     * <p>If no detector list is provided, the service uses an empty list.
     * Otherwise, it keeps an immutable copy of the supplied detectors.
     *
     * @param scanService the service responsible for scanning network subnets
     * @param inventoryService the service used to register and retrieve devices
     * @param detectors the detectors used to evaluate devices and generate alerts
     * @throws NullPointerException if the scan service or inventory service is null
     */
    public MonitoringService(ScanService scanService, InventoryService inventoryService, List<Detector> detectors) {
        this.scanService = Objects.requireNonNull(scanService, "scanService must not be null");
        this.inventoryService = Objects.requireNonNull(inventoryService, "inventoryService must not be null");
        this.detectors = detectors != null ? List.copyOf(detectors) : Collections.emptyList();
    }

    /**
     * Registers a listener to receive updates about monitoring activities.
     *
     * <p>The listener will be notified when monitoring cycles start or finish,
     * when device information is updated, and when alerts are raised.
     * A null listener is ignored.
     *
     * @param listener the listener to register
     */
    public void addListener(MonitoringListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /**
     * Removes a previously registered monitoring listener.
     *
     * <p>Once removed, the listener will no longer receive monitoring event
     * notifications from this service.
     *
     * @param listener the listener to remove
     */
    public void removeListener(MonitoringListener listener) {
        listeners.remove(listener);
    }

    /**
     * Runs a complete monitoring cycle for the specified subnet.
     *
     * <p>The process follows these steps:
     * <ol>
     *   <li>Notifies listeners that the monitoring cycle has started.</li>
     *   <li>Scans the subnet to discover available hosts.</li>
     *   <li>Registers or updates discovered hosts that have a MAC address.</li>
     *   <li>Notifies listeners whenever a device is updated.</li>
     *   <li>Retrieves the devices currently recorded in the subnet.</li>
     *   <li>Runs all registered detectors against those devices.</li>
     *   <li>Notifies listeners about any alerts and the completion of the cycle.</li>
     * </ol>
     *
     * <p>After the monitoring process finishes, the method returns a summary
     * containing the subnet, its devices, and the alerts generated during
     * that cycle.
     *
     * @param subnet the subnet to scan and monitor
     * @return a summary of the completed monitoring cycle
     * @throws NullPointerException if the subnet is null
     */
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

    /**
     * Runs all registered detectors against the supplied device list and
     * collects the alerts they generate.
     *
     * <p>Each detector checks the devices for the conditions it is designed
     * to identify. The alerts from all detectors are combined into a single
     * list.
     *
     * <p>If the device list is null or empty, no detection is performed and
     * an empty list is returned.
     *
     * @param devices the devices to evaluate
     * @return a list containing all alerts generated by the registered detectors,
     *         or an empty list if there are no devices to evaluate
     */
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
