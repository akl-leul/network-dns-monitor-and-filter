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
 * Reads ARP table output from operating systems such as Windows, Linux, and
 * macOS and extracts valid IPv4-to-MAC address mappings.
 *
 * The parser looks for lines containing an IPv4 address and a MAC address.
 * It skips blank lines, entries that do not match the expected format,
 * malformed addresses, broadcast MAC addresses, and multicast IP addresses.
 */
public class ArpTableParser {

    /**
     * Pattern used to find an IPv4 address followed by a MAC address in an
     * ARP table line. It allows optional parentheses around the IP address
     * and an optional {@code at} keyword before the MAC address.
     */
    private static final Pattern ARP_LINE_PATTERN = Pattern.compile(
            "\\(?(\\d{1,3}(?:\\.\\d{1,3}){3})\\)?\\s+(?:at\\s+)?([0-9a-fA-F]{2}(?:[:-][0-9a-fA-F]{2}){5})"
    );

    /**
     * Parses a complete ARP command output string and extracts the
     * recognized IP-to-MAC address mappings.
     *
     * The output is split into individual lines before being processed.
     *
     * @param arpOutput the full text returned by an ARP command
     * @return an unmodifiable map of parsed IP addresses and their MAC addresses;
     *         an empty map if the input is null or blank
     */
    public Map<IPAddress, MacAddress> parse(String arpOutput) {
        if (arpOutput == null || arpOutput.isBlank()) {
            return Collections.emptyMap();
        }
        return parseLines(List.of(arpOutput.split("\\R")));
    }

    /**
     * Processes ARP table lines one by one and collects valid address mappings.
     *
     * Lines that are null, blank, or do not contain an address pair matching
     * the expected pattern are ignored. Entries with invalid addresses,
     * broadcast MAC addresses, or multicast IP addresses are also skipped.
     *
     * If the same IP address appears more than once, the later valid entry
     * replaces the earlier mapping.
     *
     * @param lines the list of ARP table lines to process
     * @return an unmodifiable map containing the valid IP-to-MAC mappings;
     *         an empty map if the input is null or empty
     */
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

    /**
     * Checks whether an IPv4 address belongs to the multicast address range.
     *
     * IPv4 multicast addresses have a first octet between 224 and 239,
     * inclusive. The first octet is extracted from the numeric IP address
     * representation for this check.
     *
     * @param ip the IP address to check
     * @return {@code true} if the address is multicast; {@code false} otherwise
     */
    private boolean isMulticastIp(IPAddress ip) {
        long firstOctet = (ip.toLong() >>> 24) & 0xFF;
        return firstOctet >= 224 && firstOctet <= 239;
    }
}
