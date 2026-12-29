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
 * Creates summaries of DNS activity using the queries stored in
 * {@link QueryLogService}.
 *
 * The service calculates the total number of queries, counts blocked and
 * allowed requests, groups queries by usage category, and identifies the
 * most frequently requested domains. These summaries can be used for
 * command-line diagnostics and application reports.
 */
public class UsageLogService {

    private final QueryLogService queryLogService;
    private final CategoryClassifier categoryClassifier;

    /**
     * Creates a usage log service with the query log and category classifier
     * it needs to build usage summaries.
     *
     * @param queryLogService provides the DNS queries to summarize; must not be null
     * @param categoryClassifier determines the usage category of each queried domain;
     *                           must not be null
     * @throws NullPointerException if either dependency is null
     */
    public UsageLogService(QueryLogService queryLogService, CategoryClassifier categoryClassifier) {
        this.queryLogService = Objects.requireNonNull(queryLogService, "queryLogService must not be null");
        this.categoryClassifier = Objects.requireNonNull(categoryClassifier, "categoryClassifier must not be null");
    }

    /**
     * Builds a usage summary from the most recent DNS queries.
     *
     * The method requests at least one recent query from the query log service,
     * even if {@code sampleSize} is zero or negative. It then calculates the
     * usage statistics and includes the most frequently queried domains,
     * according to the supplied limit.
     *
     * @param sampleSize the requested number of recent queries to include;
     *                   values below one are treated as one
     * @param topDomainLimit the requested maximum number of top domains to include;
     *                       values below one are treated as one
     * @return a summary containing query counts, category totals, and top domains
     */
    public UsageSummary summarizeRecent(int sampleSize, int topDomainLimit) {
        List<DnsQuery> queries = queryLogService.getRecentQueries(Math.max(1, sampleSize));
        return buildSummary(queries, topDomainLimit);
    }

    /**
     * Builds a usage summary for DNS queries made by a specific client.
     *
     * All queries returned by the query log service for the supplied client IP
     * are included in the summary. The result contains the query totals,
     * category counts, and most frequently queried domains.
     *
     * @param clientIp the IP address of the client whose activity should be summarized;
     *                 must not be null
     * @param topDomainLimit the requested maximum number of top domains to include;
     *                       values below one are treated as one
     * @return a summary of the selected client's DNS activity
     * @throws NullPointerException if the client IP is null
     */
    public UsageSummary summarizeClient(IPAddress clientIp, int topDomainLimit) {
        Objects.requireNonNull(clientIp, "clientIp must not be null");
        List<DnsQuery> queries = queryLogService.findByClientIp(clientIp);
        return buildSummary(queries, topDomainLimit);
    }

    /**
     * Calculates usage statistics from a list of DNS queries.
     *
     * The method counts the total queries and identifies how many were blocked.
     * It also groups the queries by their usage categories and counts how often
     * each domain appears. The top domains are sorted by query count in
     * descending order. When two domains have the same count, they are sorted
     * alphabetically.
     *
     * At least one top-domain result is requested, even when
     * {@code topDomainLimit} is zero or negative.
     *
     * @param queries the DNS queries to analyze
     * @param topDomainLimit the requested maximum number of top domains to include
     * @return a usage summary containing the calculated statistics
     */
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
