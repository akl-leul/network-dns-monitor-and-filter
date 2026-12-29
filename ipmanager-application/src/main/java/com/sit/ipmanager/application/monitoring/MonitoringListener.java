package com.sit.ipmanager.application.monitoring;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.Subnet;

import java.util.List;

/**
 * Defines methods for receiving updates about automated network monitoring
 * cycles.
 *
 * <p>Classes that implement this interface can listen for different events
 * during a monitoring cycle, such as when monitoring starts, when a device's
 * information is updated, when alerts are raised, and when the cycle finishes.
 *
 * <p>All methods have default empty implementations. This means an implementing
 * class only needs to override the methods for the events it wants to handle.
 */
public interface MonitoringListener {

    /**
     * Called when a monitoring cycle begins for a subnet.
     *
     * <p>Implementations can use this method to respond to the start of a
     * monitoring operation.
     *
     * @param subnet the subnet that is about to be monitored
     */
    default void onCycleStarted(Subnet subnet) {}

    /**
     * Called when information about a monitored device has been updated.
     *
     * <p>This can be used to respond to changes detected during a monitoring
     * cycle.
     *
     * @param device the device whose information was updated
     */
    default void onDeviceUpdated(Device device) {}

    /**
     * Called when one or more alerts are raised during a monitoring cycle.
     *
     * <p>The provided list contains the alerts that were generated during
     * the monitoring operation.
     *
     * @param alerts the list of alerts raised during the monitoring cycle
     */
    default void onAlertsRaised(List<Alert> alerts) {}

    /**
     * Called when a monitoring cycle has finished.
     *
     * <p>Provides information about the subnet that was monitored, the number
     * of active devices found, and the number of alerts raised during the
     * cycle.
     *
     * @param subnet the subnet that was monitored
     * @param activeDevices the number of active devices detected
     * @param alertCount the total number of alerts raised during the cycle
     */
    default void onCycleCompleted(Subnet subnet, int activeDevices, int alertCount) {}
}
