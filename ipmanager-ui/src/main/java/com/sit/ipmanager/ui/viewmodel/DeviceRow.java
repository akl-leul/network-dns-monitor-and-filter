package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.model.Device;

/** Table row viewmodel for discovered {@link Device} entries. */
public record DeviceRow(String ipAddress, String macAddress, String hostname, String status, String lastSeen) {
    public static DeviceRow from(Device device) {
        return new DeviceRow(
                device.getIpAddress().toString(),
                device.getMacAddress().toString(),
                device.getHostname(),
                device.getStatus().name(),
                device.getLastSeen().toString());
    }
}
