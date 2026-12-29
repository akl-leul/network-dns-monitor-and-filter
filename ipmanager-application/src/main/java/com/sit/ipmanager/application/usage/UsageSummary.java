package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.core.model.UsageCategory;

import java.util.Collections;
import java.util.Map;

/**
 * Stores a summary of DNS traffic collected over a selected group of queries.
 *
 * The record contains the total number of queries, how many were blocked or
 * allowed, how queries are distributed across usage categories, and the most
 * frequently requested domains. It also provides a method for calculating
 * the percentage of queries that were blocked.
 *
 * @param totalQueries the total number of DNS queries included in the summary
 * @param blockedQueries the number of queries that were blocked
 * @param allowedQueries the number of queries that were allowed
 * @param categoryCounts the number of queries recorded for each usage category
 * @param topDomains the most frequently queried domains and their query counts
 */
public record UsageSummary(
        long totalQueries,
        long blockedQueries,
        long allowedQueries,
        Map<UsageCategory, Long> categoryCounts,
        Map<String, Long> topDomains
) {

    /**
     * Creates a usage summary and prepares its maps for read-only access.
     *
     * If either map is null, it is replaced with an empty map. Otherwise, an
     * unmodifiable view of the supplied map is stored in the record.
     *
     * @param totalQueries the total number of DNS queries
     * @param blockedQueries the number of blocked queries
     * @param allowedQueries the number of allowed queries
     * @param categoryCounts the query counts grouped by usage category; may be null
     * @param topDomains the queried domains and their counts; may be null
     */
    public UsageSummary {
        categoryCounts = categoryCounts != null ? Collections.unmodifiableMap(categoryCounts) : Map.of();
        topDomains = topDomains != null ? Collections.unmodifiableMap(topDomains) : Map.of();
    }

    /**
     * Calculates the percentage of DNS queries that were blocked.
     *
     * The percentage is calculated by dividing the blocked query count by the
     * total query count and multiplying the result by 100. If there are no
     * queries in the summary, the method returns 0.0 to avoid division by zero.
     *
     * @return the percentage of blocked queries, or 0.0 if the total query
     *         count is zero
     */
    public double blockedPercentage() {
        return totalQueries == 0 ? 0.0 : (blockedQueries * 100.0) / totalQueries;
    }
}
