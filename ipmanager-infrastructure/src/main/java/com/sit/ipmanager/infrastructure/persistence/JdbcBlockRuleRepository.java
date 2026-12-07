package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.BlockMode;
import com.sit.ipmanager.core.model.BlockRule;
import com.sit.ipmanager.core.port.BlockRuleRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link BlockRuleRepository}. */
public class JdbcBlockRuleRepository implements BlockRuleRepository {

    private final JdbcSupport jdbc;

    public JdbcBlockRuleRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(BlockRule rule) {
        if (rule == null) return;
        jdbc.executeUpdate("""
                INSERT INTO block_rules (id, domain_pattern, mode, comment, created_at, enabled)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    domain_pattern = excluded.domain_pattern,
                    mode = excluded.mode,
                    comment = excluded.comment,
                    enabled = excluded.enabled
                """, ps -> {
            ps.setString(1, rule.getId());
            ps.setString(2, rule.getDomainPattern());
            ps.setString(3, rule.getMode().name());
            ps.setString(4, rule.getComment());
            ps.setString(5, rule.getCreatedAt().toString());
            ps.setInt(6, rule.isEnabled() ? 1 : 0);
        });
    }

    @Override
    public Optional<BlockRule> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM block_rules WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public List<BlockRule> findAll() {
        return jdbc.queryList("SELECT * FROM block_rules ORDER BY domain_pattern", null, this::mapRow);
    }

    @Override
    public List<BlockRule> findEnabled() {
        return jdbc.queryList("SELECT * FROM block_rules WHERE enabled = 1 ORDER BY domain_pattern", null, this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM block_rules WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    @Override
    public boolean deleteByDomain(String domainPattern) {
        if (domainPattern == null) return false;
        return jdbc.executeUpdate("DELETE FROM block_rules WHERE domain_pattern = ?",
                ps -> ps.setString(1, domainPattern.trim().toLowerCase())) > 0;
    }

    private BlockRule mapRow(ResultSet rs) throws SQLException {
        return new BlockRule(
                rs.getString("id"),
                rs.getString("domain_pattern"),
                BlockMode.valueOf(rs.getString("mode")),
                rs.getString("comment"),
                Instant.parse(rs.getString("created_at")),
                rs.getInt("enabled") != 0);
    }
}
