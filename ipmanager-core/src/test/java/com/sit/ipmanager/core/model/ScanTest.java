package com.sit.ipmanager.core.model;

import org.junit.jupiter.api.Test;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;

class ScanTest {

    @Test
    void marksScanCompletedWithHostCount() {
        Scan scan = new Scan("scan-1", "192.168.1.0/24", ScanTrigger.MANUAL, Instant.now(), null, 0, false);
        assertFalse(scan.isSucceeded());

        scan.markCompleted(Instant.now(), 14, true);
        assertTrue(scan.isSucceeded());
        assertEquals(14, scan.getHostsFound());
        assertNotNull(scan.getCompletedAt());
    }
}
