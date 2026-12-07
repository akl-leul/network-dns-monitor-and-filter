package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.AdminUser;
import com.sit.ipmanager.core.port.AdminUserRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link AdminUserRepository}. */
public class JdbcAdminUserRepository implements AdminUserRepository {

    private final JdbcSupport jdbc;

    public JdbcAdminUserRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void save(AdminUser user) {
        if (user == null) return;
        jdbc.executeUpdate("""
                INSERT INTO admin_users (id, username, password_hash, role, created_at, last_login_at)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT(id) DO UPDATE SET
                    password_hash = excluded.password_hash,
                    role = excluded.role,
                    last_login_at = excluded.last_login_at
                """, ps -> {
            ps.setString(1, user.getId());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getCreatedAt().toString());
            ps.setString(6, user.getLastLoginAt() != null ? user.getLastLoginAt().toString() : null);
        });
    }

    @Override
    public Optional<AdminUser> findById(String id) {
        if (id == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM admin_users WHERE id = ?",
                ps -> ps.setString(1, id), this::mapRow).stream().findFirst();
    }

    @Override
    public Optional<AdminUser> findByUsername(String username) {
        if (username == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM admin_users WHERE username = ?",
                ps -> ps.setString(1, username.trim()), this::mapRow).stream().findFirst();
    }

    @Override
    public List<AdminUser> findAll() {
        return jdbc.queryList("SELECT * FROM admin_users ORDER BY username", null, this::mapRow);
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null) return false;
        return jdbc.executeUpdate("DELETE FROM admin_users WHERE id = ?",
                ps -> ps.setString(1, id)) > 0;
    }

    private AdminUser mapRow(ResultSet rs) throws SQLException {
        String lastLogin = rs.getString("last_login_at");
        return new AdminUser(
                rs.getString("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("role"),
                Instant.parse(rs.getString("created_at")),
                lastLogin != null && !lastLogin.isBlank() ? Instant.parse(lastLogin) : null);
    }
}
