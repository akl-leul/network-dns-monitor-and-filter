package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.AuditLogEntry;
import com.sit.ipmanager.core.port.AuditLogRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

/** SQLite-backed implementation of {@link AuditLogRepository}. */
public class JdbcAuditLogRepository implements AuditLogRepository {

    private final JdbcSupport jdbc;

    public JdbcAuditLogRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(AuditLogEntry entry) {
        if (entry == null) return;
        jdbc.executeUpdate("""
                INSERT INTO audit_logs (id, timestamp, actor, action, target, details)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO NOTHING
                """, ps -> {
            ps.setString(1, entry.id());
            ps.setString(2, entry.timestamp().toString());
            ps.setString(3, entry.actor());
            ps.setString(4, entry.action());
            ps.setString(5, entry.target());
            ps.setString(6, entry.details());
        });
    }

    @Override
    public List<AuditLogEntry> findAll() {
        return jdbc.queryList("SELECT * FROM audit_logs ORDER BY timestamp DESC", null, this::mapRow);
    }

    @Override
    public List<AuditLogEntry> findRecent(int limit) {
        int safeLimit = Math.max(1, limit);
        return jdbc.queryList("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT ?",
                ps -> ps.setInt(1, safeLimit), this::mapRow);
    }

    private AuditLogEntry mapRow(ResultSet rs) throws SQLException {
        return new AuditLogEntry(
                rs.getString("id"),
                rs.getString("actor"),
                rs.getString("action"),
                rs.getString("target"),
                Instant.parse(rs.getString("timestamp")),
                rs.getString("details"));
    }
}
