package com.sit.ipmanager.infrastructure.logparser;

import com.sit.ipmanager.core.model.DnsLogEntry;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.QueryDecision;
import com.sit.ipmanager.core.port.LogParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses dnsmasq query log lines into {@link DnsLogEntry} records. */
public class DnsmasqLogParser implements LogParser {

    private static final Pattern QUERY_PATTERN = Pattern.compile(
            "^([A-Z][a-z]{2}\\s+\\d{1,2}\\s+\\d{2}:\\d{2}:\\d{2})\\s+dnsmasq\\[\\d+]:\\s+query\\[[^]]+]\\s+(\\S+)\\s+from\\s+(\\d+\\.\\d+\\.\\d+\\.\\d+)$");
    private static final DateTimeFormatter SYSLOG_FMT =
            DateTimeFormatter.ofPattern("MMM d HH:mm:ss yyyy", Locale.ENGLISH);

    @Override
    public List<DnsLogEntry> parse(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
        List<DnsLogEntry> entries = new ArrayList<>();
        int currentYear = Year.now(ZoneOffset.UTC).getValue();

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            Matcher matcher = QUERY_PATTERN.matcher(trimmed);
            if (!matcher.matches()) {
                continue;
            }
            String tsPart = matcher.group(1).replaceAll("\\s+", " ");
            Instant ts = parseSyslogTimestamp(tsPart, currentYear);
            String domain = matcher.group(2);
            IPAddress clientIp = IPAddress.parse(matcher.group(3));
            entries.add(new DnsLogEntry(
                    UUID.randomUUID().toString(), ts, clientIp, domain, QueryDecision.ALLOWED, formatName(), line));
        }
        return entries;
    }

    private Instant parseSyslogTimestamp(String text, int year) {
        try {
            LocalDateTime ldt = LocalDateTime.parse(text + " " + year, SYSLOG_FMT);
            return ldt.toInstant(ZoneOffset.UTC);
        } catch (DateTimeParseException ex) {
            return Instant.now();
        }
    }

    @Override
    public String formatName() {
        return "DNSMASQ";
    }
}
