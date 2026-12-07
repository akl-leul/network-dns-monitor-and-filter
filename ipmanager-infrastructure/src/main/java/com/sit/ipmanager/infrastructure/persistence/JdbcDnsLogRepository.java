package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.exception.DatabaseException;
import com.sit.ipmanager.core.model.DnsLogEntry;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.QueryDecision;
import com.sit.ipmanager.core.port.DnsLogRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

/** SQLite-backed implementation of {@link DnsLogRepository}. */
public class JdbcDnsLogRepository implements DnsLogRepository {

    private final JdbcSupport jdbc;

    public JdbcDnsLogRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void saveAll(List<DnsLogEntry> entries) {
        if (entries == null || entries.isEmpty()) return;
        try (Connection conn = jdbc.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO dns_logs (id, timestamp, client_ip, domain, decision, source_format, raw_line)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT(id) DO NOTHING
                    """)) {
                for (DnsLogEntry entry : entries) {
                    ps.setString(1, entry.id());
                    ps.setString(2, entry.timestamp().toString());
                    ps.setString(3, entry.clientIp().toString());
                    ps.setString(4, entry.domain());
                    ps.setString(5, entry.decision().name());
                    ps.setString(6, entry.sourceFormat());
                    ps.setString(7, entry.rawLine());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to save DnsLogEntry batch", ex);
        }
    }

    @Override
    public List<DnsLogEntry> findAll() {
        return jdbc.queryList("SELECT * FROM dns_logs ORDER BY timestamp DESC", null, this::mapRow);
    }

    @Override
    public int deleteOlderThan(Instant cutoff) {
        if (cutoff == null) return 0;
        return jdbc.executeUpdate("DELETE FROM dns_logs WHERE timestamp < ?",
                ps -> ps.setString(1, cutoff.toString()));
    }

    private DnsLogEntry mapRow(ResultSet rs) throws SQLException {
        return new DnsLogEntry(
                rs.getString("id"),
                Instant.parse(rs.getString("timestamp")),
                IPAddress.parse(rs.getString("client_ip")),
                rs.getString("domain"),
                QueryDecision.valueOf(rs.getString("decision")),
                rs.getString("source_format"),
                rs.getString("raw_line"));
    }
}
