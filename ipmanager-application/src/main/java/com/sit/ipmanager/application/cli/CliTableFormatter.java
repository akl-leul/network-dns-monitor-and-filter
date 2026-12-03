package com.sit.ipmanager.application.cli;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.BlockRule;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DnsQuery;

import java.util.List;

/**
 * Formats devices, DNS rules, query logs, and alerts into aligned ASCII tables
 * for interactive command-line output.
 */
public final class CliTableFormatter {

    private CliTableFormatter() {
    }

    public static String formatDevices(List<Device> devices) {
        if (devices == null || devices.isEmpty()) {
            return "(no tracked devices)";
        }
        List<String> headers = List.of("IP Address", "MAC Address", "Hostname", "Status");
        List<List<String>> rows = devices.stream()
                .map(d -> List.of(
                        d.getIpAddress().toString(),
                        d.getMacAddress().toString(),
                        d.getHostname().isBlank() ? "-" : d.getHostname(),
                        d.getStatus().name()
                ))
                .toList();
        return renderTable(headers, rows);
    }

    public static String formatRules(List<BlockRule> rules) {
        if (rules == null || rules.isEmpty()) {
            return "(no active DNS rules)";
        }
        List<String> headers = List.of("Rule ID", "Domain", "Mode", "Enabled", "Comment");
        List<List<String>> rows = rules.stream()
                .map(r -> List.of(
                        r.getId().length() > 8 ? r.getId().substring(0, 8) : r.getId(),
                        r.getDomainPattern(),
                        r.getMode().name(),
                        Boolean.toString(r.isEnabled()),
                        r.getComment() == null ? "" : r.getComment()
                ))
                .toList();
        return renderTable(headers, rows);
    }

    public static String formatQueries(List<DnsQuery> queries) {
        if (queries == null || queries.isEmpty()) {
            return "(no DNS queries logged)";
        }
        List<String> headers = List.of("Client IP", "Domain", "Result", "Matched Rule");
        List<List<String>> rows = queries.stream()
                .map(q -> List.of(
                        q.getClientIp().toString(),
                        q.getDomain(),
                        q.isBlocked() ? "BLOCKED" : "ALLOWED",
                        q.getMatchedRule() == null ? "-" : q.getMatchedRule()
                ))
                .toList();
        return renderTable(headers, rows);
    }

    public static String formatAlerts(List<Alert> alerts) {
        if (alerts == null || alerts.isEmpty()) {
            return "(no alerts)";
        }
        List<String> headers = List.of("Severity", "Type", "Message");
        List<List<String>> rows = alerts.stream()
                .map(a -> List.of(a.getSeverity().name(), a.getType().name(), a.getMessage()))
                .toList();
        return renderTable(headers, rows);
    }

    public static String renderTable(List<String> headers, List<List<String>> rows) {
        int cols = headers.size();
        int[] widths = new int[cols];
        for (int i = 0; i < cols; i++) {
            widths[i] = headers.get(i).length();
        }
        for (List<String> row : rows) {
            for (int i = 0; i < Math.min(cols, row.size()); i++) {
                String cell = row.get(i) != null ? row.get(i) : "";
                widths[i] = Math.max(widths[i], cell.length());
            }
        }

        StringBuilder sb = new StringBuilder();
        appendRow(sb, headers, widths);
        appendSeparator(sb, widths);
        for (List<String> row : rows) {
            appendRow(sb, row, widths);
        }
        return sb.toString();
    }

    private static void appendRow(StringBuilder sb, List<String> row, int[] widths) {
        for (int i = 0; i < widths.length; i++) {
            String cell = i < row.size() && row.get(i) != null ? row.get(i) : "";
            sb.append(String.format("%-" + widths[i] + "s", cell));
            if (i < widths.length - 1) {
                sb.append(" | ");
            }
        }
        sb.append('\n');
    }

    private static void appendSeparator(StringBuilder sb, int[] widths) {
        for (int i = 0; i < widths.length; i++) {
            sb.append("-".repeat(widths[i]));
            if (i < widths.length - 1) {
                sb.append("-+-");
            }
        }
        sb.append('\n');
    }
}
