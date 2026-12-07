package com.sit.ipmanager.infrastructure.dns;

import com.sit.ipmanager.core.model.IPAddress;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DnsCacheTest {

    @Test
    void cachesAndInvalidatesEntries() {
        DnsCache cache = new DnsCache(10);
        IPAddress ip = IPAddress.parse("93.184.216.34");
        cache.put("example.com", List.of(ip), Duration.ofMinutes(5));

        assertEquals(List.of(ip), cache.get("example.com").orElseThrow());
        assertEquals(1L, cache.getHitCount());

        cache.invalidate("example.com");
        assertTrue(cache.get("example.com").isEmpty());
    }
}
