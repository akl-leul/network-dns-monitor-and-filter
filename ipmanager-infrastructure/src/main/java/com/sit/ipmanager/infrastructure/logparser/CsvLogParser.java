package com.sit.ipmanager.infrastructure.logparser;

import com.sit.ipmanager.core.exception.ImportException;
import com.sit.ipmanager.core.model.DnsLogEntry;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.QueryDecision;
import com.sit.ipmanager.core.port.LogParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Parses generic CSV DNS logs with columns: timestamp,client_ip,domain,decision. */
public class CsvLogParser implements LogParser {

    @Override
    public List<DnsLogEntry> parse(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<DnsLogEntry> entries = new ArrayList<>();
        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            if (lineNumber == 1 && trimmed.toLowerCase().startsWith("timestamp,")) {
                continue;
            }
            String[] cols = trimmed.split(",");
            if (cols.length < 4) {
                throw new ImportException("Malformed CSV log at line " + lineNumber + ": " + line);
            }
            try {
                Instant ts = Instant.parse(cols[0].trim());
                IPAddress ip = IPAddress.parse(cols[1].trim());
                String domain = cols[2].trim();
                QueryDecision decision = QueryDecision.valueOf(cols[3].trim().toUpperCase());
                entries.add(new DnsLogEntry(UUID.randomUUID().toString(), ts, ip, domain, decision, formatName(), line));
            } catch (RuntimeException ex) {
                throw new ImportException("Invalid CSV log entry at line " + lineNumber + ": " + line, ex);
            }
        }
        return entries;
    }

    @Override
    public String formatName() {
        return "CSV";
    }
}
