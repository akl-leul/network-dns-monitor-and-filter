package com.sit.ipmanager.infrastructure.logparser;

import com.sit.ipmanager.core.model.DnsLogEntry;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.QueryDecision;
import com.sit.ipmanager.core.port.LogParser;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Parses Squid proxy {@code access.log} lines into {@link DnsLogEntry} records. */
public class SquidLogParser implements LogParser {

    @Override
    public List<DnsLogEntry> parse(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<DnsLogEntry> entries = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            String[] parts = trimmed.split("\\s+");
            if (parts.length < 7) {
                continue;
            }
            Instant ts = parseEpochSeconds(parts[0]);
            IPAddress clientIp = IPAddress.parse(parts[2]);
            String status = parts[3];
            String url = parts[6];
            String domain = extractHost(url);
            if (domain == null || domain.isBlank()) {
                continue;
            }
            QueryDecision decision = status.contains("DENIED") ? QueryDecision.BLOCKED : QueryDecision.ALLOWED;
            entries.add(new DnsLogEntry(
                    UUID.randomUUID().toString(), ts, clientIp, domain, decision, formatName(), line));
        }
        return entries;
    }

    private Instant parseEpochSeconds(String raw) {
        try {
            double epoch = Double.parseDouble(raw);
            long secs = (long) epoch;
            long nanos = (long) ((epoch - secs) * 1_000_000_000L);
            return Instant.ofEpochSecond(secs, nanos);
        } catch (NumberFormatException ex) {
            return Instant.now();
        }
    }

    private String extractHost(String target) {
        if (target == null || target.isBlank()) {
            return null;
        }
        if (target.contains("://")) {
            try {
                return URI.create(target).getHost();
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        int colon = target.indexOf(':');
        return colon > 0 ? target.substring(0, colon) : target;
    }

    @Override
    public String formatName() {
        return "SQUID";
    }
}
