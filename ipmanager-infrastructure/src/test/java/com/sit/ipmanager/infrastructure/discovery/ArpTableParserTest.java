package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ArpTableParserTest {

    private final ArpTableParser parser = new ArpTableParser();

    @Test
    void parsesEmptyAndSingleAndMultipleInterfaces() throws Exception {
        assertTrue(parser.parse(readResource("/arp/arp-empty.txt")).isEmpty());

        Map<IPAddress, MacAddress> single = parser.parse(readResource("/arp/arp-single-interface.txt"));
        assertEquals(2, single.size());

        Map<IPAddress, MacAddress> multi = parser.parse(readResource("/arp/arp-multiple-interfaces.txt"));
        assertEquals(3, multi.size());
    }

    private String readResource(String path) throws Exception {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            assertNotNull(is, "Missing resource " + path);
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
