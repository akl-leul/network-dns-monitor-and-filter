package com.sit.ipmanager.infrastructure.logparser;

import com.sit.ipmanager.core.model.DnsLogEntry;
import com.sit.ipmanager.core.model.QueryDecision;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class SquidLogParserTest {

    @Test
    void parsesSquidAccessLogAndDetectsDenied() throws Exception {
        SquidLogParser parser = new SquidLogParser();
        Path log = Path.of(getClass().getResource("/logs/squid-access.log").toURI());
        List<DnsLogEntry> entries = parser.parse(log);
        assertEquals(2, entries.size());
        assertEquals(QueryDecision.ALLOWED, entries.get(0).decision());
        assertEquals(QueryDecision.BLOCKED, entries.get(1).decision());
    }
}
