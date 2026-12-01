package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Coordinates DNS query evaluation, records results into {@link QueryLogService},
 * and broadcasts events to registered {@link QueryListener} subscribers.
 */
public class QueryRecorder {

    private final FilterEngine filterEngine;
    private final QueryLogService queryLogService;
    private final List<QueryListener> listeners = new CopyOnWriteArrayList<>();

    public QueryRecorder(FilterEngine filterEngine, QueryLogService queryLogService) {
        this.filterEngine = Objects.requireNonNull(filterEngine, "filterEngine must not be null");
        this.queryLogService = Objects.requireNonNull(queryLogService, "queryLogService must not be null");
    }

    public void addListener(QueryListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(QueryListener listener) {
        listeners.remove(listener);
    }

    public FilterDecision recordEvaluation(IPAddress clientIp, String domain) {
        Objects.requireNonNull(clientIp, "clientIp must not be null");
        FilterDecision decision = filterEngine.evaluate(domain);
        DnsQuery query = new DnsQuery(
                decision.domain(),
                clientIp,
                Instant.now(),
                decision.blocked(),
                decision.matchedRule()
        );
        queryLogService.log(query);
        for (QueryListener listener : listeners) {
            listener.onQueryEvaluated(query, decision);
        }
        return decision;
    }
}
