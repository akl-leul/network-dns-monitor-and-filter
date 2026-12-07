package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.model.RegisteredDevice;

/** Table row viewmodel for authorized {@link RegisteredDevice} inventory entries. */
public record InventoryRow(String id, String macAddress, String assignedIp, String hostname, String owner, String department) {
    public static InventoryRow from(RegisteredDevice device) {
        return new InventoryRow(
                device.getId(),
                device.getMacAddress().toString(),
                device.getAssignedIp() != null ? device.getAssignedIp().toString() : "-",
                device.getHostname(),
                device.getOwner(),
                device.getDepartment());
    }
}
