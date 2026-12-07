package com.sit.ipmanager.ui.viewmodel;

import com.sit.ipmanager.core.model.DnsQuery;

/** Table row viewmodel for live {@link DnsQuery} feed items. */
public record QueryFeedRow(String timestamp, String clientIp, String domain, String decision, String matchedRule) {
    public static QueryFeedRow from(DnsQuery query) {
        return new QueryFeedRow(
                query.getTimestamp().toString(),
                query.getClientIp().toString(),
                query.getDomain(),
                query.isBlocked() ? "BLOCKED" : "ALLOWED",
                query.getMatchedRule() != null ? query.getMatchedRule() : "-");
    }
}
