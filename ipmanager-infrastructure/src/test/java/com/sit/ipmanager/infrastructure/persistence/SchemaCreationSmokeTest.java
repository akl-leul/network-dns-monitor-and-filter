package com.sit.ipmanager.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

class SchemaCreationSmokeTest {

    @Test
    void createsCoreTables(@TempDir Path tempDir) throws Exception {
        String url = "jdbc:sqlite:" + tempDir.resolve("smoke.db");
        MigrationRunner runner = new MigrationRunner(url);
        runner.migrate();

        try (Connection conn = runner.openConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='devices'")) {
            assertTrue(rs.next());
        }
    }
}
