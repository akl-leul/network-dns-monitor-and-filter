package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.exception.DatabaseException;
import com.sit.ipmanager.core.model.AppCatalogEntry;
import com.sit.ipmanager.core.model.UsageCategory;
import com.sit.ipmanager.core.port.AppCatalogRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link AppCatalogRepository}. */
public class JdbcAppCatalogRepository implements AppCatalogRepository {

    private final JdbcSupport jdbc;

    public JdbcAppCatalogRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void saveAll(List<AppCatalogEntry> entries) {
        if (entries == null || entries.isEmpty()) return;
        try (Connection conn = jdbc.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO app_catalog (domain_pattern, app_name, category)
                    VALUES (?, ?, ?)
                    ON CONFLICT(domain_pattern) DO UPDATE SET
                        app_name = excluded.app_name,
                        category = excluded.category
                    """)) {
                for (AppCatalogEntry entry : entries) {
                    ps.setString(1, entry.domainPattern());
                    ps.setString(2, entry.appName());
                    ps.setString(3, entry.category().name());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to save AppCatalogEntry batch", ex);
        }
    }

    @Override
    public Optional<AppCatalogEntry> findByDomain(String domain) {
        if (domain == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM app_catalog WHERE domain_pattern = ?",
                ps -> ps.setString(1, domain.trim().toLowerCase()), this::mapRow).stream().findFirst();
    }

    @Override
    public List<AppCatalogEntry> findAll() {
        return jdbc.queryList("SELECT * FROM app_catalog ORDER BY app_name", null, this::mapRow);
    }

    private AppCatalogEntry mapRow(ResultSet rs) throws SQLException {
        return new AppCatalogEntry(
                rs.getString("domain_pattern"),
                rs.getString("app_name"),
                UsageCategory.valueOf(rs.getString("category")));
    }
}
