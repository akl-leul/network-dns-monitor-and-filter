package com.sit.ipmanager.core.port;

import com.sit.ipmanager.core.model.AuditLogEntry;
import java.util.List;

/** Port for recording and querying administrative {@link AuditLogEntry} events. */
public interface AuditLogRepository {
    void save(AuditLogEntry entry);
    List<AuditLogEntry> findAll();
    List<AuditLogEntry> findRecent(int limit);
}
