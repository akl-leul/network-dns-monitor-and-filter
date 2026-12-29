package com.sit.ipmanager.application.cli;

import com.sit.ipmanager.core.alert.Alert;
import com.sit.ipmanager.core.model.BlockRule;
import com.sit.ipmanager.core.model.Device;
import com.sit.ipmanager.core.model.DnsQuery;

import java.util.List;

/**
 * Converts network devices, DNS filtering rules, DNS query logs, and alerts
 * into readable ASCII tables for display in the command-line interface.
 *
 * This class helps keep command-line output organized by placing information
 * into columns with consistent widths. Each formatting method receives a list
 * of application objects, extracts the information needed for display, and
 * passes the resulting rows to the common table-rendering method.
 *
 * If a list is empty or null, the appropriate method returns a message
 * explaining that there is no information to display.
 *
 * This is a utility class, so it does not need to be instantiated.
 */
public final class CliTableFormatter {

    /**
     * Prevents objects of this utility class from being created.
     */
    private CliTableFormatter() {
    }

    /**
     * Formats the devices currently tracked by the application into a table.
     *
     * The table displays each device's IP address, MAC address, hostname,
     * and current status. If a device does not have a hostname, a dash is
     * displayed instead.
     *
     * @param devices list of network devices to display
     * @return formatted device table, or a message when no devices are available
     */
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

    /**
     * Formats DNS blocking and allowing rules into a readable table.
     *
     * Each row contains the rule ID, domain pattern, filtering mode,
     * enabled status, and comment. Rule IDs longer than eight characters
     * are shortened for display. A missing comment is shown as an empty
     * field.
     *
     * @param rules list of DNS rules to display
     * @return formatted rules table, or a message when no rules are available
     */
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

    /**
     * Formats recorded DNS queries into a table.
     *
     * The table shows the client IP address, requested domain, query result,
     * and the rule responsible for blocking the request when applicable.
     * Queries that are not blocked are displayed as allowed. If no rule
     * matched a query, a dash is displayed in the matched-rule column.
     *
     * @param queries list of DNS queries to display
     * @return formatted DNS query table, or a message when no queries are available
     */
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

    /**
     * Formats network and security alerts into a table.
     *
     * Each alert is displayed with its severity, type, and message so that
     * users can quickly understand what happened and how serious it is.
     *
     * @param alerts list of alerts to display
     * @return formatted alert table, or a message when no alerts are available
     */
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

    /**
     * Builds a complete ASCII table using the supplied column headers and rows.
     *
     * The method first checks the length of the header and cell contents to
     * determine the required width of each column. It then prints the headers,
     * a separator line, and all data rows with their contents aligned.
     *
     * If a row has fewer values than the number of headers, the missing
     * columns are displayed as empty spaces.
     *
     * @param headers column names displayed at the top of the table
     * @param rows data rows containing the values to display
     * @return complete formatted ASCII table as a string
     */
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

    /**
     * Adds one formatted row to the table.
     *
     * Each cell is padded with spaces so that its content lines up with
     * the corresponding column. Missing or null values are treated as
     * empty strings. A new line is added after the row is completed.
     *
     * @param sb StringBuilder that stores the table being created
     * @param row values that should appear in the current row
     * @param widths calculated width of each table column
     */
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

    /**
     * Adds a separator line between the table headers and its data rows.
     *
     * The length of each section matches the calculated width of its
     * corresponding column. The sections are joined using plus signs
     * and hyphens to keep the table structure clear.
     *
     * @param sb StringBuilder that stores the table being created
     * @param widths calculated width of each table column
     */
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
