package com.sit.ipmanager.core.exception;

/**
 * Unchecked runtime exception thrown when importing CSV files, log files, or
 * similar external data sources fails.
 *
 * <p>Extending {@link RuntimeException} lets parsing, formatting, or file-reading
 * errors propagate without forcing every intermediate method to declare checked
 * exceptions.
 */
public class ImportException extends RuntimeException {

    /**
     * Creates a new import exception with a human-readable message explaining
     * what went wrong during the import.
     *
     * @param message details describing the import failure
     */
    public ImportException(String message) {
        super(message);
    }

    /**
     * Creates a new import exception with a message and the underlying error
     * that triggered the import failure.
     *
     * @param message details describing the import failure
     * @param cause the lower-level exception (such as an I/O or parse error) that caused this failure
     */
    public ImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
