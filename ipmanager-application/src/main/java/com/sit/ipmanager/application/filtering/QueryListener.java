package com.sit.ipmanager.application.filtering;

import com.sit.ipmanager.core.model.DnsQuery;

/**
 * Observer notified whenever a DNS query has been evaluated by the filter engine.
 */
@FunctionalInterface
public interface QueryListener {

    void onQueryEvaluated(DnsQuery query, FilterDecision decision);
}
