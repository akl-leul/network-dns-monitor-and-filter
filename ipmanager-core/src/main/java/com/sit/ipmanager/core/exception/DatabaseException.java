package com.sit.ipmanager.core.exception;

/**
 * Unchecked runtime exception thrown when a database read, write, or other
 * persistence operation cannot be completed.
 *
 * <p>Because this extends {@link RuntimeException}, callers do not have to declare
 * or catch it on every method signature, allowing storage failures to bubble up
 * to layers that handle recovery, logging, or error reporting.
 */
public class DatabaseException extends RuntimeException {

    /**
     * Creates a new database exception with a human-readable explanation of what failed.
     *
     * @param message details describing the persistence failure
     */
    public DatabaseException(String message) {
        super(message);
    }

    /**
     * Creates a new database exception with an explanation and the underlying error
     * that triggered the failure.
     *
     * @param message details describing the persistence failure
     * @param cause the lower-level exception (such as a JDBC or I/O error) that caused this failure
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
