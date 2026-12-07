package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.model.ScanResult;

/** Table row viewmodel for {@link ScanResult} host observations. */
public record ScanResultRow(String ipAddress, String macAddress, String hostname, String vendor, boolean reachable) {
    public static ScanResultRow from(ScanResult result) {
        return new ScanResultRow(
                result.ipAddress().toString(),
                result.macAddress() != null ? result.macAddress().toString() : "-",
                result.hostname(),
                result.vendor(),
                result.reachable());
    }
}
