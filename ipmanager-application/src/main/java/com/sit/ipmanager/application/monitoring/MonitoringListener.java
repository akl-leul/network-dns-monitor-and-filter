package com.sit.ipmanager.application.monitoring;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.Subnet;

import java.util.List;

/**
 * Observer notified during and after automated subnet monitoring cycles.
 */
public interface MonitoringListener {

    default void onCycleStarted(Subnet subnet) {}

    default void onDeviceUpdated(Device device) {}

    default void onAlertsRaised(List<Alert> alerts) {}

    default void onCycleCompleted(Subnet subnet, int activeDevices, int alertCount) {}
}
