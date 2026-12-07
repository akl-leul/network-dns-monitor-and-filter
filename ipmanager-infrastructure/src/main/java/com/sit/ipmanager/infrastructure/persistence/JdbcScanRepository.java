package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.Scan;
import com.sit.ipmanager.core.model.ScanTrigger;
import com.sit.ipmanager.core.port.ScanRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link ScanRepository}. */
public class JdbcScanRepository implements ScanRepository {

    private final JdbcSupport jdbc;

    public JdbcScanRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(Scan scan) {
        if (scan == null) return;
        jdbc.executeUpdate("""
                INSERT INTO scans (id, subnet_cidr, trigger_type, started_at, completed_at, hosts_found, succeeded)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    completed_at = excluded.completed_at,
                    hosts_found = excluded.hosts_found,
                    succeeded = excluded.succeeded
                """, ps -> {
            ps.setString(1, scan.getId());
            ps.setString(2, scan.getSubnetCidr());
            ps.setString(3, scan.getTrigger().name());
            ps.setString(4, scan.getStartedAt().toString());
            ps.setString(5, scan.getCompletedAt() != null ? scan.getCompletedAt().toString() : null);
            ps.setInt(6, scan.getHostsFound());
            ps.setInt(7, scan.isSucceeded() ? 1 : 0);
        });
    }

    @Override
    public Optional<Scan> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM scans WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public List<Scan> findAll() {
        return jdbc.queryList("SELECT * FROM scans ORDER BY started_at DESC", null, this::mapRow);
    }

    @Override
    public List<Scan> findRecent(int limit) {
        int safeLimit = Math.max(1, limit);
        return jdbc.queryList("SELECT * FROM scans ORDER BY started_at DESC LIMIT ?",
                ps -> ps.setInt(1, safeLimit), this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM scans WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private Scan mapRow(ResultSet rs) throws SQLException {
        String completed = rs.getString("completed_at");
        return new Scan(
                rs.getString("id"),
                rs.getString("subnet_cidr"),
                ScanTrigger.valueOf(rs.getString("trigger_type")),
                Instant.parse(rs.getString("started_at")),
                completed != null && !completed.isBlank() ? Instant.parse(completed) : null,
                rs.getInt("hosts_found"),
                rs.getInt("succeeded") != 0);
    }
}
