package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.exception.DatabaseException;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.ScanResult;
import com.sit.ipmanager.core.port.ScanResultRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

/** SQLite-backed implementation of {@link ScanResultRepository}. */
public class JdbcScanResultRepository implements ScanResultRepository {

    private final JdbcSupport jdbc;

    public JdbcScanResultRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void saveAll(List<ScanResult> results) {
        if (results == null || results.isEmpty()) return;
        try (Connection conn = jdbc.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO scan_results
                        (id, scan_id, ip_address, mac_address, hostname, vendor, reachable, observed_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT(id) DO NOTHING
                    """)) {
                for (ScanResult r : results) {
                    ps.setString(1, r.id());
                    ps.setString(2, r.scanId());
                    ps.setString(3, r.ipAddress().toString());
                    ps.setString(4, r.macAddress() != null ? r.macAddress().toString() : null);
                    ps.setString(5, r.hostname());
                    ps.setString(6, r.vendor());
                    ps.setInt(7, r.reachable() ? 1 : 0);
                    ps.setString(8, r.observedAt().toString());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to save ScanResult batch", ex);
        }
    }

    @Override
    public List<ScanResult> findByScanId(String scanId) {
        if (scanId == null) return List.of();
        return jdbc.queryList("SELECT * FROM scan_results WHERE scan_id = ? ORDER BY ip_address",
                ps -> ps.setString(1, scanId), this::mapRow);
    }

    private ScanResult mapRow(ResultSet rs) throws SQLException {
        String macStr = rs.getString("mac_address");
        return new ScanResult(
                rs.getString("id"),
                rs.getString("scan_id"),
                IPAddress.parse(rs.getString("ip_address")),
                macStr != null && !macStr.isBlank() ? MacAddress.parse(macStr) : null,
                rs.getString("hostname"),
                rs.getString("vendor"),
                rs.getInt("reachable") != 0,
                Instant.parse(rs.getString("observed_at")));
    }
}
