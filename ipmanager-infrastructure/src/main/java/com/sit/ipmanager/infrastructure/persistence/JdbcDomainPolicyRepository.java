package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.DomainPolicy;
import com.sit.ipmanager.core.model.PolicyAction;
import com.sit.ipmanager.core.model.RuleScopeType;
import com.sit.ipmanager.core.model.RuleTargetType;
import com.sit.ipmanager.core.port.DomainPolicyRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link DomainPolicyRepository}. */
public class JdbcDomainPolicyRepository implements DomainPolicyRepository {

    private final JdbcSupport jdbc;

    public JdbcDomainPolicyRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(DomainPolicy policy) {
        if (policy == null) return;
        jdbc.executeUpdate("""
                INSERT INTO domain_policies
                    (id, scope_type, scope_value, target_type, target_value, action, schedule_id, enabled, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    scope_type = excluded.scope_type,
                    scope_value = excluded.scope_value,
                    target_type = excluded.target_type,
                    target_value = excluded.target_value,
                    action = excluded.action,
                    schedule_id = excluded.schedule_id,
                    enabled = excluded.enabled
                """, ps -> {
            ps.setString(1, policy.getId());
            ps.setString(2, policy.getScopeType().name());
            ps.setString(3, policy.getScopeValue());
            ps.setString(4, policy.getTargetType().name());
            ps.setString(5, policy.getTargetValue());
            ps.setString(6, policy.getAction().name());
            ps.setString(7, policy.getScheduleId());
            ps.setInt(8, policy.isEnabled() ? 1 : 0);
            ps.setString(9, policy.getCreatedAt().toString());
        });
    }

    @Override
    public Optional<DomainPolicy> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM domain_policies WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public List<DomainPolicy> findAll() {
        return jdbc.queryList("SELECT * FROM domain_policies ORDER BY created_at DESC", null, this::mapRow);
    }

    @Override
    public List<DomainPolicy> findEnabled() {
        return jdbc.queryList("SELECT * FROM domain_policies WHERE enabled = 1 ORDER BY created_at DESC", null, this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM domain_policies WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private DomainPolicy mapRow(ResultSet rs) throws SQLException {
        return new DomainPolicy(
                rs.getString("id"),
                RuleScopeType.valueOf(rs.getString("scope_type")),
                rs.getString("scope_value"),
                RuleTargetType.valueOf(rs.getString("target_type")),
                rs.getString("target_value"),
                PolicyAction.valueOf(rs.getString("action")),
                rs.getString("schedule_id"),
                rs.getInt("enabled") != 0,
                Instant.parse(rs.getString("created_at")));
    }
}
