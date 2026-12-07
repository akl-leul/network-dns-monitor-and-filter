package com.sit.ipmanager.ui.viewmodel;

/** Table row viewmodel for aggregated website usage statistics. */
public record WebsiteUsageRow(String displayName, String domain, String category, long queryCount) {
}
