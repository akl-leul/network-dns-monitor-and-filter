package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

/**
 * In-memory rolling buffer for recording, auditing, and searching evaluated DNS queries.
 */
public class QueryLogService {

    private final int maxEntries;
    private final Deque<DnsQuery> queryHistory = new ConcurrentLinkedDeque<>();

    public QueryLogService(int maxEntries) {
        this.maxEntries = Math.max(100, maxEntries);
    }

    public QueryLogService() {
        this(5000);
    }

    public void log(DnsQuery query) {
        if (query == null) return;
        queryHistory.addFirst(query);
        while (queryHistory.size() > maxEntries) {
            queryHistory.pollLast();
        }
    }

    public List<DnsQuery> getRecentQueries(int limit) {
        return queryHistory.stream().limit(Math.max(1, limit)).collect(Collectors.toList());
    }

    public List<DnsQuery> findByClientIp(IPAddress clientIp) {
        if (clientIp == null) return Collections.emptyList();
        return queryHistory.stream()
                .filter(q -> clientIp.equals(q.getClientIp()))
                .collect(Collectors.toList());
    }

    public long getBlockedCount() {
        return queryHistory.stream().filter(DnsQuery::isBlocked).count();
    }

    public long getTotalCount() {
        return queryHistory.size();
    }

    public void clear() {
        queryHistory.clear();
    }
}
