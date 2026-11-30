package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.Device;
import java.util.List;

/** Evaluates discovered network devices to produce security and anomaly alerts. */
public interface Detector {
    List<Alert> detect(List<Device> activeDevices);
}
