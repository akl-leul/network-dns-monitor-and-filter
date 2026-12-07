package com.sit.ipmanager.infrastructure.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class MigrationRunnerTest {

    @Test
    void runsMigrationsIdempotently(@TempDir Path tempDir) {
        String url = "jdbc:sqlite:" + tempDir.resolve("migrate.db");
        MigrationRunner runner = new MigrationRunner(url);
        assertDoesNotThrow(runner::migrate);
        assertDoesNotThrow(runner::migrate);
    }
}
