package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.UsageCategory;

import java.util.Collections;
import java.util.Map;

/**
 * Aggregated DNS traffic statistics across a queried sample window.
 */
public record UsageSummary(
        long totalQueries,
        long blockedQueries,
        long allowedQueries,
        Map<UsageCategory, Long> categoryCounts,
        Map<String, Long> topDomains
) {

    public UsageSummary {
        categoryCounts = categoryCounts != null ? Collections.unmodifiableMap(categoryCounts) : Map.of();
        topDomains = topDomains != null ? Collections.unmodifiableMap(topDomains) : Map.of();
    }

    public double blockedPercentage() {
        return totalQueries == 0 ? 0.0 : (blockedQueries * 100.0) / totalQueries;
    }
}
