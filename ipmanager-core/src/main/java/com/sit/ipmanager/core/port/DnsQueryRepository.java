package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DnsQuery;
import java.time.Instant;
import java.util.List;

/** Port for persisting and querying live {@link DnsQuery} events. */
public interface DnsQueryRepository {
    void save(DnsQuery query);
    List<DnsQuery> findRecent(int limit);
    List<DnsQuery> findAll();
    int deleteOlderThan(Instant cutoff);
}
