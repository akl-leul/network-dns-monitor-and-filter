```java
package com.sit.ipmanager.core.exception;

/**
 * This exception is thrown when the application encounters a problem while
 * importing data from an external source.
 *
 * <p>Importing data means reading information from another source, such as a
 * CSV file or a log file, and adding that information to the application.
 * Importing can fail for different reasons. For example, the file might not
 * exist, the application might not have permission to open it, a line might
 * have an unexpected format, or one of the values might be invalid.
 *
 * <p>This is an unchecked exception because it extends
 * {@link RuntimeException}. This means Java does not require methods to
 * catch it or declare it in their {@code throws} clause. It should be caught
 * wherever the application can handle the problem properly, such as showing
 * the user an error message explaining why the file could not be imported.
 */
public class ImportException extends RuntimeException {

    /**
     * Creates an import exception with a message describing the problem.
     *
     * <p>This constructor is useful when the application detects an import
     * problem directly and there is no other exception to include. For
     * example, it can be used when the application checks a file and finds
     * that a required value is missing from one of its lines.
     *
     * @param message a description of the import problem; including the
     *                affected file name or line number can make the problem
     *                easier to understand and locate
     */
    public ImportException(String message) {
        super(message);
    }

    /**
     * Creates an import exception with a message and the original cause of
     * the problem.
     *
     * <p>This constructor is useful when another exception occurs during
     * the import process and needs to be reported as an import-related
     * error. For example, an {@code IOException} might occur while reading
     * a file, or a {@code NumberFormatException} might occur while
     * converting imported text into a number.
     *
     * <p>Passing the original exception as the cause preserves information
     * about the first error. This makes debugging easier because developers
     * can inspect both the import error message and the original exception
     * to understand what caused the failure.
     *
     * @param message a description of the import problem
     * @param cause   the original exception or error that caused the import
     *                to fail; this can be {@code null} if the original cause
     *                is not available
     */
    public ImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
```
