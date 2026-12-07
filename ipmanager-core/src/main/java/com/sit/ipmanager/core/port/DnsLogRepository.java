package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.DnsLogEntry;
import java.time.Instant;
import java.util.List;

/** Port for storing and querying imported {@link DnsLogEntry} records. */
public interface DnsLogRepository {
    void saveAll(List<DnsLogEntry> entries);
    List<DnsLogEntry> findAll();
    int deleteOlderThan(Instant cutoff);
}
