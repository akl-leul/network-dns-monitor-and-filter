package com.sit.ipmanager.infrastructure.logparser;

import com.sit.ipmanager.core.exception.ImportException;
import com.sit.ipmanager.core.model.DnsLogEntry;
import com.sit.ipmanager.core.model.QueryDecision;
import org.junit.jupiter.api.Test;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class CsvLogParserTest {

    private final CsvLogParser parser = new CsvLogParser();

    @Test
    void parsesValidCsvLogAndRejectsMalformedRows() throws Exception {
        Path valid = Path.of(getClass().getResource("/logs/generic.csv").toURI());
        List<DnsLogEntry> entries = parser.parse(valid);
        assertEquals(2, entries.size());
        assertEquals(QueryDecision.BLOCKED, entries.get(0).decision());

        Path malformed = Path.of(getClass().getResource("/logs/malformed.csv").toURI());
        assertThrows(ImportException.class, () -> parser.parse(malformed));
    }
}
