package com.sit.ipmanager.infrastructure.persistence;

import com.sit.ipmanager.core.model.AllocationState;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.IpAllocation;
import com.sit.ipmanager.core.model.MacAddress;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class JdbcIpAllocationRepositoryTest {

    @Test
    void savesAndDeletesAllocations(@TempDir Path tempDir) {
        String url = "jdbc:sqlite:" + tempDir.resolve("alloc.db");
        new MigrationRunner(url).migrate();
        JdbcIpAllocationRepository repo = new JdbcIpAllocationRepository(url);

        IPAddress ip = IPAddress.parse("192.168.1.33");
        IpAllocation alloc = new IpAllocation(ip, MacAddress.parse("00:11:22:33:44:55"), "pc-33", AllocationState.ALLOCATED, Instant.now());
        repo.save(alloc);

        assertTrue(repo.findByIp(ip).isPresent());
        assertTrue(repo.deleteByIp(ip));
        assertTrue(repo.findAll().isEmpty());
    }
}
