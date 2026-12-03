package com.sit.ipmanager.application.usage;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.UsageCategory;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Computes DNS usage summaries, per-category counts, and top queried domains
 * from {@link QueryLogService} for CLI diagnostics and reporting.
 */
public class UsageLogService {

    private final QueryLogService queryLogService;
    private final CategoryClassifier categoryClassifier;

    public UsageLogService(QueryLogService queryLogService, CategoryClassifier categoryClassifier) {
        this.queryLogService = Objects.requireNonNull(queryLogService, "queryLogService must not be null");
        this.categoryClassifier = Objects.requireNonNull(categoryClassifier, "categoryClassifier must not be null");
    }

    public UsageSummary summarizeRecent(int sampleSize, int topDomainLimit) {
        List<DnsQuery> queries = queryLogService.getRecentQueries(Math.max(1, sampleSize));
        return buildSummary(queries, topDomainLimit);
    }

    public UsageSummary summarizeClient(IPAddress clientIp, int topDomainLimit) {
        Objects.requireNonNull(clientIp, "clientIp must not be null");
        List<DnsQuery> queries = queryLogService.findByClientIp(clientIp);
        return buildSummary(queries, topDomainLimit);
    }

    private UsageSummary buildSummary(List<DnsQuery> queries, int topDomainLimit) {
        long total = queries.size();
        long blocked = 0;
        Map<UsageCategory, Long> categories = new EnumMap<>(UsageCategory.class);
        Map<String, Long> domainCounts = new HashMap<>();

        for (DnsQuery query : queries) {
            if (query.isBlocked()) {
                blocked++;
            }
            UsageCategory category = categoryClassifier.classify(query.getDomain());
            categories.merge(category, 1L, Long::sum);
            domainCounts.merge(query.getDomain(), 1L, Long::sum);
        }

        Map<String, Long> topDomains = new LinkedHashMap<>();
        domainCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(Math.max(1, topDomainLimit))
                .forEach(e -> topDomains.put(e.getKey(), e.getValue()));

        return new UsageSummary(total, blocked, total - blocked, categories, topDomains);
    }
}
