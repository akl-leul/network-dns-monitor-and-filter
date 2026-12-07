package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.exception.DatabaseException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Executes embedded SQLite schema migrations idempotently against a JDBC URL.
 */
public class MigrationRunner {

    private static final String V1_RESOURCE = "/db/migration/V1__init.sql";
    private final String jdbcUrl;

    public MigrationRunner(String jdbcUrl) {
        this.jdbcUrl = Objects.requireNonNull(jdbcUrl, "jdbcUrl must not be null");
    }

    public Connection openConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public void migrate() {
        String sql = loadResource(V1_RESOURCE);
        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                executeSqlScript(conn, sql);
                if (!isVersionApplied(conn, 1)) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO schema_migrations (version, applied_at) VALUES (?, ?)")) {
                        ps.setInt(1, 1);
                        ps.setString(2, Instant.now().toString());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DatabaseException("Failed to run database migrations on " + jdbcUrl, ex);
        }
    }

    private boolean isVersionApplied(Connection conn, int version) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM schema_migrations WHERE version = ?")) {
            ps.setInt(1, version);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void executeSqlScript(Connection conn, String script) throws SQLException {
        String cleaned = script.lines()
                .filter(line -> !line.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));
        for (String statement : cleaned.split(";")) {
            String trimmed = statement.trim();
            if (!trimmed.isEmpty()) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    private String loadResource(String path) {
        try (InputStream is = MigrationRunner.class.getResourceAsStream(path)) {
            if (is == null) {
                throw new DatabaseException("Migration resource not found: " + path);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException ex) {
            throw new DatabaseException("Failed to read migration resource: " + path, ex);
        }
    }
}
