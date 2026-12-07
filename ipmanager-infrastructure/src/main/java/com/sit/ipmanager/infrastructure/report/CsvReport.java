package com.sit.ipmanager.infrastructure.report;

import com.sit.ipmanager.core.port.Exportable;
import com.sit.ipmanager.core.report.Report;
import com.sit.ipmanager.core.report.ReportSection;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Renders structured {@link Report} data into RFC-4180 compliant CSV output
 * and writes reports to disk.
 */
public class CsvReport implements Exportable {

    @Override
    public void export(Report report, Path destination) throws IOException {
        writeToFile(report, destination);
    }

    public String render(Report report) {
        Objects.requireNonNull(report, "report must not be null");
        StringBuilder out = new StringBuilder();
        out.append("# ").append(report.title()).append(" (Generated: ").append(report.generatedAt()).append(")\n");

        for (ReportSection section : report.sections()) {
            out.append("\n# Section: ").append(section.title()).append('\n');
            if (!section.headers().isEmpty()) {
                out.append(formatRow(section.headers())).append('\n');
            }
            for (List<String> row : section.rows()) {
                out.append(formatRow(row)).append('\n');
            }
        }
        return out.toString();
    }

    public Path writeToFile(Report report, Path destination) throws IOException {
        Objects.requireNonNull(destination, "destination must not be null");
        if (destination.getParent() != null) {
            Files.createDirectories(destination.getParent());
        }
        Files.writeString(destination, render(report), StandardCharsets.UTF_8);
        return destination;
    }

    private String formatRow(List<String> columns) {
        return columns.stream().map(this::escapeCsv).collect(Collectors.joining(","));
    }

    private String escapeCsv(String value) {
        String text = value == null ? "" : value;
        boolean needsQuotes = text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r");
        if (!needsQuotes) {
            return text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
