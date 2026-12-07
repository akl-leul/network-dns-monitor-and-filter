package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import com.sit.ipmanager.core.model.RegisteredDevice;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class JdbcInventoryRepositoryTest {

    @Test
    void savesFindsAndDeletesRegisteredDevices(@TempDir Path tempDir) {
        String url = "jdbc:sqlite:" + tempDir.resolve("inventory.db");
        new MigrationRunner(url).migrate();
        JdbcInventoryRepository repo = new JdbcInventoryRepository(url);

        MacAddress mac = MacAddress.parse("00:1A:2B:3C:4D:5E");
        RegisteredDevice device = new RegisteredDevice(
                "inv-1", mac, IPAddress.parse("192.168.1.10"), "lab-pc", "Admin", "CS", "", Instant.now());
        repo.save(device);

        assertTrue(repo.findByMac(mac).isPresent());
        assertEquals(1, repo.findAll().size());
        assertTrue(repo.deleteById("inv-1"));
        assertTrue(repo.findAll().isEmpty());
    }
}
