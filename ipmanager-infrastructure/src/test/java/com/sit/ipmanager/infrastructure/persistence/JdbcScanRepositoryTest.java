package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.Scan;
import com.sit.ipmanager.core.model.ScanTrigger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class JdbcScanRepositoryTest {

    @Test
    void savesAndQueriesRecentScans(@TempDir Path tempDir) {
        String url = "jdbc:sqlite:" + tempDir.resolve("scans.db");
        new MigrationRunner(url).migrate();
        JdbcScanRepository repo = new JdbcScanRepository(url);

        Scan scan = new Scan("scan-1", "192.168.1.0/24", ScanTrigger.MANUAL, Instant.now(), Instant.now(), 12, true);
        repo.save(scan);

        assertEquals(1, repo.findRecent(10).size());
        assertTrue(repo.findById("scan-1").orElseThrow().isSucceeded());
    }
}
