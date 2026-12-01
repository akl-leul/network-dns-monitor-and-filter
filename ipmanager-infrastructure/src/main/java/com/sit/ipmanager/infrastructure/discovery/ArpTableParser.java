package com.sit.ipmanager.infrastructure.discovery;

import com.sit.ipmanager.core.exception.InvalidAddressException;
import com.sit.ipmanager.core.model.IPAddress;
import com.sit.ipmanager.core.model.MacAddress;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses output from OS {@code arp -a} commands (Windows, Linux, macOS)
 * into clean IPv4-to-MAC address mappings while ignoring incomplete or broadcast entries.
 */
public class ArpTableParser {

    private static final Pattern ARP_LINE_PATTERN = Pattern.compile(
            "\\(?(\\d{1,3}(?:\\.\\d{1,3}){3})\\)?\\s+(?:at\\s+)?([0-9a-fA-F]{2}(?:[:-][0-9a-fA-F]{2}){5})"
    );

    public Map<IPAddress, MacAddress> parse(String arpOutput) {
        if (arpOutput == null || arpOutput.isBlank()) {
            return Collections.emptyMap();
        }
        return parseLines(List.of(arpOutput.split("\\R")));
    }

    public Map<IPAddress, MacAddress> parseLines(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<IPAddress, MacAddress> mappings = new LinkedHashMap<>();
        for (String line : lines) {
            if (line == null || line.isBlank()) {
                continue;
            }
            Matcher matcher = ARP_LINE_PATTERN.matcher(line);
            if (!matcher.find()) {
                continue;
            }
            try {
                IPAddress ip = IPAddress.parse(matcher.group(1));
                MacAddress mac = MacAddress.parse(matcher.group(2));
                if (!mac.isBroadcast() && !isMulticastIp(ip)) {
                    mappings.put(ip, mac);
                }
            } catch (InvalidAddressException ignored) {
                // Skip malformed or partial ARP rows
            }
        }
        return Collections.unmodifiableMap(mappings);
    }

    private boolean isMulticastIp(IPAddress ip) {
        long firstOctet = (ip.toLong() >>> 24) & 0xFF;
        return firstOctet >= 224 && firstOctet <= 239;
    }
}
