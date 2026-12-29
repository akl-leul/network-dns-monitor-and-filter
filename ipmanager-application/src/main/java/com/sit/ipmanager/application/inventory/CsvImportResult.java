package com.sit.ipmanager.application.inventory;

import java.util.List;
import java.util.Objects;

/**
 * Stores a summary of a CSV device-inventory import operation.
 *
 * <p>It keeps track of how many rows were found in the CSV file, how many
 * devices were successfully imported, how many rows were skipped, and any
 * errors that occurred during the import process.
 *
 * <p>The error list is made immutable when the result is created. If no error
 * list is provided, an empty list is used instead.
 *
 * @param totalRows the total number of rows processed from the CSV file
 * @param importedCount the number of devices successfully imported
 * @param skippedCount the number of rows that were skipped during the import
 * @param errors a list of messages describing errors encountered during the import
 */
public record CsvImportResult(
        int totalRows,
        int importedCount,
        int skippedCount,
        List<String> errors
) {
    /**
     * Creates a new import result and ensures that the error list cannot be
     * modified after the result has been created.
     *
     * <p>If the provided error list is {@code null}, it is replaced with an
     * empty list.
     *
     * @param totalRows the total number of rows processed
     * @param importedCount the number of successfully imported devices
     * @param skippedCount the number of skipped rows
     * @param errors the list of import error messages, or {@code null}
     */
    public CsvImportResult {
        errors = errors != null ? List.copyOf(errors) : List.of();
    }

    /**
     * Checks whether any errors were recorded during the CSV import.
     *
     * @return {@code true} if the error list contains at least one message,
     *         or {@code false} if no errors were recorded
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
