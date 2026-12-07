package com.sit.ipmanager.ui.viewmodel;

/** Table row viewmodel for aggregated application usage. */
public record AppUsageRow(String appName, String category, long queryCount, long blockedCount) {
}
