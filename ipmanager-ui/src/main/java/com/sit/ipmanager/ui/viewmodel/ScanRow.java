package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.model.Scan;

/** Table row viewmodel for {@link Scan} execution history entries. */
public record ScanRow(String id, String subnetCidr, String trigger, String startedAt, int hostsFound, boolean succeeded) {
    public static ScanRow from(Scan scan) {
        return new ScanRow(
                scan.getId(),
                scan.getSubnetCidr(),
                scan.getTrigger().name(),
                scan.getStartedAt().toString(),
                scan.getHostsFound(),
                scan.isSucceeded());
    }
}
