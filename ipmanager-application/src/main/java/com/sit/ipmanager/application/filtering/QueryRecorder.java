package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Coordinates the evaluation and recording of DNS queries.
 *
 * <p>This class connects the {@link FilterEngine}, {@link QueryLogService},
 * and registered {@link QueryListener} objects. When a DNS query is received,
 * it sends the domain to the filter engine, creates a record containing
 * the evaluation result, stores that record in the query history, and
 * notifies all registered listeners.</p>
 *
 * <p>The listener collection uses {@link CopyOnWriteArrayList}, allowing
 * listeners to be added or removed safely while notifications are being
 * sent.</p>
 */
public class QueryRecorder {

    /**
     * Engine responsible for checking queried domains against filtering rules.
     */
    private final FilterEngine filterEngine;

    /**
     * Service responsible for storing evaluated DNS queries in the history.
     */
    private final QueryLogService queryLogService;

    /**
     * Stores listeners that should be notified whenever a DNS query
     * has been evaluated and recorded.
     */
    private final List<QueryListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Creates a query recorder using the provided filtering engine and
     * query log service.
     *
     * <p>Both dependencies are required because the recorder needs the
     * filtering engine to evaluate queries and the log service to store
     * their results.</p>
     *
     * @param filterEngine engine used to evaluate DNS queries
     * @param queryLogService service used to store evaluated queries
     * @throws NullPointerException if either dependency is null
     */
    public QueryRecorder(FilterEngine filterEngine, QueryLogService queryLogService) {
        this.filterEngine = Objects.requireNonNull(filterEngine, "filterEngine must not be null");
        this.queryLogService = Objects.requireNonNull(queryLogService, "queryLogService must not be null");
    }

    /**
     * Registers a listener to receive notifications after DNS queries
     * have been evaluated.
     *
     * <p>If the supplied listener is null, it is ignored. Otherwise,
     * it is added to the collection of listeners.</p>
     *
     * @param listener listener to register for query evaluation events
     */
    public void addListener(QueryListener listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    /**
     * Removes a previously registered listener.
     *
     * <p>After removal, the listener will no longer receive notifications
     * from future query evaluations. If the listener is not registered,
     * no changes are made.</p>
     *
     * @param listener listener to remove
     */
    public void removeListener(QueryListener listener) {
        listeners.remove(listener);
    }

    /**
     * Evaluates a DNS query, records its result, and notifies registered
     * listeners about the evaluation.
     *
     * <p>The domain is first checked by the filtering engine. A
     * {@link DnsQuery} record is then created using the normalized domain,
     * client IP address, current timestamp, blocking result, and matched
     * filtering rule. The record is stored in the query log before all
     * registered listeners are notified.</p>
     *
     * @param clientIp IP address of the client that made the DNS query
     * @param domain domain name requested by the client
     * @return filtering decision produced by the filter engine
     * @throws NullPointerException if the client IP address is null
     */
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
