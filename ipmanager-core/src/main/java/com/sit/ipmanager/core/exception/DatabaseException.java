```java
package com.sit.ipmanager.core.exception;

/**
 * Represents an error that occurs when the application cannot complete
 * an operation involving the database.
 *
 * <p>This exception can be used when the application fails to save,
 * retrieve, update, or delete data. It provides a common way to report
 * database-related problems without requiring other parts of the
 * application to know which database system is being used or how
 * it works internally.
 *
 * <p>This class extends {@link RuntimeException}, which makes it an
 * unchecked exception. This means Java does not require methods to
 * declare it using a {@code throws} clause or force the application
 * to handle it with a try-catch block.
 *
 * <p>If the exception is not caught, it moves up through the calling
 * methods until it is handled or causes the current thread to stop.
 * It should be handled wherever the application can take an appropriate
 * action, such as recording the error, recovering from the problem,
 * or informing the user that the database operation failed.
 */
public class DatabaseException extends RuntimeException {

    /**
     * Creates a database exception with a message explaining the problem.
     *
     * <p>This constructor is useful when the application needs to report
     * a database error but does not have another exception to provide
     * as the original cause.
     *
     * <p>The supplied message is stored by the parent
     * {@link RuntimeException} class and can later be accessed using
     * {@link #getMessage()}.
     *
     * @param message a readable description explaining what went wrong
     *                during the database operation
     */
    public DatabaseException(String message) {
        super(message);
    }

    /**
     * Creates a database exception with a message and the original
     * exception that caused the problem.
     *
     * <p>This constructor is useful when another exception occurs during
     * a database operation and needs to be reported as a DatabaseException.
     * For example, a lower-level database error such as
     * {@code SQLException} can be wrapped inside this exception.
     *
     * <p>Keeping the original cause makes debugging easier because its
     * details and stack trace are preserved. This helps developers
     * understand where the problem originally happened instead of
     * seeing only the general database error.
     *
     * <p>The original cause can later be accessed using
     * {@link #getCause()}. It is also possible to pass null when
     * the original cause is not available or is unknown.
     *
     * @param message
