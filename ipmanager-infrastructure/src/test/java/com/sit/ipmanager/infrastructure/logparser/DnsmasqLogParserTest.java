package com.sit.ipmanager.infrastructure.logparser;

import com.sit.ipmanager.core.model.DnsLogEntry;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DnsmasqLogParserTest {

    @Test
    void parsesDnsmasqQueryLines() throws Exception {
        DnsmasqLogParser parser = new DnsmasqLogParser();
        Path log = Path.of(getClass().getResource("/logs/dnsmasq.log").toURI());
        List<DnsLogEntry> entries = parser.parse(log);
        assertEquals(2, entries.size());
        assertEquals("github.com", entries.get(0).domain());
    }
}
