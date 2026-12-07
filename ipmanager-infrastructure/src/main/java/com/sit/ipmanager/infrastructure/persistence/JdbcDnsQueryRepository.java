package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.DnsQuery;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.port.DnsQueryRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

/** SQLite-backed implementation of {@link DnsQueryRepository}. */
public class JdbcDnsQueryRepository implements DnsQueryRepository {

    private final JdbcSupport jdbc;

    public JdbcDnsQueryRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(DnsQuery query) {
        if (query == null) return;
        jdbc.executeUpdate("""
                INSERT INTO dns_queries (domain, client_ip, timestamp, blocked, matched_rule)
                VALUES (?, ?, ?, ?, ?)
                """, ps -> {
            ps.setString(1, query.getDomain());
            ps.setString(2, query.getClientIp().toString());
            ps.setString(3, query.getTimestamp().toString());
            ps.setInt(4, query.isBlocked() ? 1 : 0);
            ps.setString(5, query.getMatchedRule());
        });
    }

    @Override
    public List<DnsQuery> findRecent(int limit) {
        int safeLimit = Math.max(1, limit);
        return jdbc.queryList("SELECT * FROM dns_queries ORDER BY id DESC LIMIT ?",
                ps -> ps.setInt(1, safeLimit), this::mapRow);
    }

    @Override
    public List<DnsQuery> findAll() {
        return jdbc.queryList("SELECT * FROM dns_queries ORDER BY id DESC", null, this::mapRow);
    }

    @Override
    public int deleteOlderThan(Instant cutoff) {
        if (cutoff == null) return 0;
        return jdbc.executeUpdate("DELETE FROM dns_queries WHERE timestamp < ?",
                ps -> ps.setString(1, cutoff.toString()));
    }

    private DnsQuery mapRow(ResultSet rs) throws SQLException {
        return new DnsQuery(
                rs.getString("domain"),
                IPAddress.parse(rs.getString("client_ip")),
                Instant.parse(rs.getString("timestamp")),
                rs.getInt("blocked") != 0,
                rs.getString("matched_rule"));
    }
}
