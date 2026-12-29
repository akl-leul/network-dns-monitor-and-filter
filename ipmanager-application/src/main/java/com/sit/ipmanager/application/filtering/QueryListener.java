package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.DnsQuery;

/**
 * Defines a listener that receives notifications whenever a DNS query
 * has been checked by the filtering engine.
 *
 * <p>Implementations of this interface can use the notification to
 * respond to evaluated queries, such as recording query information,
 * monitoring filtering decisions, or updating application logs.</p>
 *
 * <p>This is a functional interface, meaning it has only one abstract
 * method and can therefore be implemented using a lambda expression.</p>
 */
@FunctionalInterface
public interface QueryListener {

    /**
     * Called after a DNS query has been evaluated by the filtering engine.
     *
     * <p>The method receives both the original DNS query and the decision
     * made by the filter. The decision indicates whether the query was
     * allowed, blocked, or had no matching filtering rule.</p>
     *
     * @param query DNS query that was evaluated
     * @param decision filtering result produced for the query
     */
    void onQueryEvaluated(DnsQuery query, FilterDecision decision);
}
