package com.sit.ipmanager.infrastructure.discovery;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PingOutputParserTest {

    private final PingOutputParser parser = new PingOutputParser();

    @Test
    void detectsReachableAndExtractsLatency() {
        String output = "Reply from 192.168.1.1: bytes=32 time=4ms TTL=64";
        assertTrue(parser.isReachable(output));
        assertEquals(4L, parser.extractLatencyMillis(output).orElse(-1));
        assertFalse(parser.isReachable("Request timed out."));
    }
}
