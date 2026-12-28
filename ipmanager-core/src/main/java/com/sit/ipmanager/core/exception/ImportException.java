package com.sit.ipmanager.core.exception;

/**
 * The error the application throws when bringing in outside data goes wrong.
 *
 * <p>Importing means reading information from somewhere else, such as a CSV
 * file or a log file, and loading it into the application. This can fail for
 * many reasons: the file cannot be found or opened, a line is not laid out as
 * expected, or a value does not make sense.
 *
 * <p>This is an unchecked exception, because it extends
 * {@link RuntimeException}. Java does not force you to catch it or to add it
 * to a method's {@code throws} clause. Catch it wherever you can do something
 * useful, such as telling the user which file could not be imported.
 */
public class ImportException extends RuntimeException {

    /**
     * Creates an import exception with a description of what went wrong.
     *
     * <p>Use this when there is no other exception behind the failure, for
     * example when your own check finds a line with a missing value.
     *
     * @param message a plain explanation of what failed; it helps to name the
     *                file or line that caused the problem
     */
    public ImportException(String message) {
        super(message);
    }

    /**
     * Creates an import exception that also remembers the original error.
     *
     * <p>Use this when you have caught a lower-level exception, such as an
     * {@code IOException} or a {@code NumberFormatException}, and want to
     * throw this one in its place. Keeping the original error makes the real
     * source of the problem much easier to find.
     *
     * @param message a plain explanation of what failed
     * @param cause   the original error that led to this one; it may be
     *                {@code null} if the cause is not known
     */
    public ImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
