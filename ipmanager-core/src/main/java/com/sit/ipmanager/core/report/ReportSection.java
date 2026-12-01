package com.sit.ipmanager.core.report;

import java.util.List;
import java.util.Objects;

/**
 * Tabular section inside a generated monitoring or DNS audit {@link Report}.
 */
public record ReportSection(String title, List<String> headers, List<List<String>> rows) {

    public ReportSection {
        Objects.requireNonNull(title, "title must not be null");
        headers = headers != null ? List.copyOf(headers) : List.of();
        rows = rows != null ? rows.stream().map(List::copyOf).toList() : List.of();
    }
}
