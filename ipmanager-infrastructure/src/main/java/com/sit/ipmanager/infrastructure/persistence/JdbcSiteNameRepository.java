package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.exception.DatabaseException;
import com.sit.ipmanager.core.model.SiteName;
import com.sit.ipmanager.core.port.SiteNameRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** SQLite-backed implementation of {@link SiteNameRepository}. */
public class JdbcSiteNameRepository implements SiteNameRepository {

    private final JdbcSupport jdbc;

    public JdbcSiteNameRepository(String jdbcUrl) {
        this.jdbc = new JdbcSupport(jdbcUrl);
    }

    @Override
    public void saveAll(List<SiteName> entries) {
        if (entries == null || entries.isEmpty()) return;
        try (Connection conn = jdbc.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO site_names (domain_pattern, display_name)
                    VALUES (?, ?)
                    ON CONFLICT(domain_pattern) DO UPDATE SET display_name = excluded.display_name
                    """)) {
                for (SiteName entry : entries) {
                    ps.setString(1, entry.domainPattern());
                    ps.setString(2, entry.displayName());
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to save SiteName batch", ex);
        }
    }

    @Override
    public Optional<SiteName> findByDomain(String domain) {
        if (domain == null) return Optional.empty();
        return jdbc.queryList("SELECT * FROM site_names WHERE domain_pattern = ?",
                ps -> ps.setString(1, domain.trim().toLowerCase()), this::mapRow).stream().findFirst();
    }

    @Override
    public List<SiteName> findAll() {
        return jdbc.queryList("SELECT * FROM site_names ORDER BY display_name", null, this::mapRow);
    }

    private SiteName mapRow(ResultSet rs) throws SQLException {
        return new SiteName(rs.getString("domain_pattern"), rs.getString("display_name"));
    }
}
