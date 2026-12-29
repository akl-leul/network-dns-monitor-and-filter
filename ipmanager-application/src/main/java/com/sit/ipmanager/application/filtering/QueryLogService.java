package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

/**
 * Stores and manages a temporary history of DNS queries evaluated by the
 * filtering system.
 *
 * <p>The service keeps DNS query records in memory so they can be reviewed,
 * searched, and used for basic monitoring and auditing. New queries are
 * added to the beginning of the history, meaning the most recent queries
 * are always stored first.</p>
 *
 * <p>The history has a maximum number of entries. When this limit is
 * exceeded, the oldest records are removed automatically to make room
 * for newer ones.</p>
 *
 * <p>The service uses a concurrent deque to support access from multiple
 * threads.</p>
 */
public class QueryLogService {

    /**
     * Maximum number of DNS query records that can be kept in the history.
     */
    private final int maxEntries;

    /**
     * Stores recorded DNS queries, with the newest query at the beginning
     * and the oldest query at the end.
     */
    private final Deque<DnsQuery> queryHistory = new ConcurrentLinkedDeque<>();

    /**
     * Creates a query log service with the specified maximum history size.
     *
     * <p>The maximum number of entries is set to at least 100, even if
     * a smaller value is provided.</p>
     *
     * @param maxEntries requested maximum number of queries to keep
     */
    public QueryLogService(int maxEntries) {
        this.maxEntries = Math.max(100, maxEntries);
    }

    /**
     * Creates a query log service with a default history capacity of 5000
     * DNS query records.
     */
    public QueryLogService() {
        this(5000);
    }

    /**
     * Adds a DNS query to the history.
     *
     * <p>The new query is placed at the beginning of the history so that
     * the most recent queries can be retrieved first. If the history
     * exceeds its maximum capacity, the oldest entries are removed until
     * the configured limit is reached.</p>
     *
     * <p>If the supplied query is null, nothing is added.</p>
     *
     * @param query DNS query record to store
     */
    public void log(DnsQuery query) {
        if (query == null) return;
        queryHistory.addFirst(query);
        while (queryHistory.size() > maxEntries) {
            queryHistory.pollLast();
        }
    }

    /**
     * Retrieves the most recent DNS queries from the history.
     *
     * <p>The returned list starts with the newest query. At least one
     * entry is requested because the supplied limit is adjusted to a
     * minimum value of 1.</p>
     *
     * @param limit maximum number of recent queries to retrieve
     * @return list containing the most recent stored queries
     */
    public List<DnsQuery> getRecentQueries(int limit) {
        return queryHistory.stream().limit(Math.max(1, limit)).collect(Collectors.toList());
    }

    /**
     * Finds all recorded DNS queries made by a specific client IP address.
     *
     * <p>The method searches the stored history and returns only queries
     * whose client IP matches the supplied address. If the address is null,
     * an empty list is returned.</p>
     *
     * @param clientIp IP address of the client whose queries should be found
     * @return list of DNS queries associated with the specified client IP
     */
    public List<DnsQuery> findByClientIp(IPAddress clientIp) {
        if (clientIp == null) return Collections.emptyList();
        return queryHistory.stream()
                .filter(q -> clientIp.equals(q.getClientIp()))
                .collect(Collectors.toList());
    }

    /**
     * Counts how many stored DNS queries were blocked by the filtering system.
     *
     * @return number of blocked queries currently in the history
     */
    public long getBlockedCount() {
        return queryHistory.stream().filter(DnsQuery::isBlocked).count();
    }

    /**
     * Returns the total number of DNS query records currently stored.
     *
     * @return total number of entries in the query history
     */
    public long getTotalCount() {
        return queryHistory.size();
    }

    /**
     * Removes all recorded DNS queries from the history.
     *
     * <p>After this method is called, the query history is empty and
     * the count of stored queries becomes zero.</p>
     */
    public void clear() {
        queryHistory.clear();
    }
}
