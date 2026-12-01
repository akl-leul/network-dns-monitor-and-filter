package com.sit.ipmanager.core.report;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Immutable report aggregate containing titled sections and generation metadata.
 */
public record Report(String title, Instant generatedAt, List<ReportSection> sections) {

    public Report {
        Objects.requireNonNull(title, "title must not be null");
        generatedAt = generatedAt != null ? generatedAt : Instant.now();
        sections = sections != null ? List.copyOf(sections) : List.of();
    }
}
