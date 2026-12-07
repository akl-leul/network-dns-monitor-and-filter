package com.sit.ipmanager.application.inventory;

import java.util.List;
import java.util.Objects;

/** Summary of a CSV device-inventory import operation. */
public record CsvImportResult(
        int totalRows,
        int importedCount,
        int skippedCount,
        List<String> errors
) {
    public CsvImportResult {
        errors = errors != null ? List.copyOf(errors) : List.of();
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
