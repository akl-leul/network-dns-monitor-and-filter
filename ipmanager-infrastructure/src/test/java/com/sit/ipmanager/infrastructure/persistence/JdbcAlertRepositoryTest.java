package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.alert.DuplicateIpAlert;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class JdbcAlertRepositoryTest {

    @Test
    void savesQueriesAndAcknowledgesAlerts(@TempDir Path tempDir) {
        String url = "jdbc:sqlite:" + tempDir.resolve("alerts.db");
        new MigrationRunner(url).migrate();
        JdbcAlertRepository repo = new JdbcAlertRepository(url);

        DuplicateIpAlert alert = new DuplicateIpAlert(
                IPAddress.parse("192.168.1.50"),
                MacAddress.parse("00:11:22:33:44:55"),
                MacAddress.parse("AA:BB:CC:DD:EE:FF"),
                Instant.now());
        repo.save(alert);

        assertEquals(1, repo.findUnacknowledged().size());
        assertTrue(repo.acknowledge(alert.getId()));
        assertTrue(repo.findUnacknowledged().isEmpty());
        assertTrue(repo.findById(alert.getId()).orElseThrow() instanceof DuplicateIpAlert);
    }
}
