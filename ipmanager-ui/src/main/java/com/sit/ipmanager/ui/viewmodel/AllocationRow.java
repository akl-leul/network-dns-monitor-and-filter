package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.model.IpAllocation;

/** Table row viewmodel for {@link IpAllocation} entries. */
public record AllocationRow(String ipAddress, String macAddress, String hostname, String state, String allocatedAt) {
    public static AllocationRow from(IpAllocation allocation) {
        return new AllocationRow(
                allocation.getIpAddress().toString(),
                allocation.getMacAddress() != null ? allocation.getMacAddress().toString() : "-",
                allocation.getHostname(),
                allocation.getState().name(),
                allocation.getAllocatedAt().toString());
    }
}
