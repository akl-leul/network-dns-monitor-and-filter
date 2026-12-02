package com.sit.ipmanager.infrastructure.discovery;

import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses ping command output across Windows, Linux, and macOS formats
 * to determine host reachability and round-trip latency in milliseconds.
 */
public class PingOutputParser {

    private static final Pattern RTT_PATTERN = Pattern.compile(
            "(?:time|temps|zeit)\\s*([<=])\\s*(\\d+(?:\\.\\d+)?)\\s*ms",
            Pattern.CASE_INSENSITIVE
    );

    public boolean isReachable(String pingOutput) {
        return extractLatencyMillis(pingOutput).isPresent();
    }

    public OptionalLong extractLatencyMillis(String pingOutput) {
        if (pingOutput == null || pingOutput.isBlank()) {
            return OptionalLong.empty();
        }
        String lower = pingOutput.toLowerCase();
        if (lower.contains("destination host unreachable")
                || lower.contains("request timed out")
                || lower.contains("100% packet loss")
                || lower.contains("100.0% packet loss")) {
            return OptionalLong.empty();
        }

        Matcher matcher = RTT_PATTERN.matcher(pingOutput);
        if (!matcher.find()) {
            return OptionalLong.empty();
        }
        String operator = matcher.group(1);
        double value = Double.parseDouble(matcher.group(2));
        if ("<".equals(operator) && value <= 1.0) {
            return OptionalLong.of(1L);
        }
        return OptionalLong.of(Math.max(1L, Math.round(value)));
    }
}
