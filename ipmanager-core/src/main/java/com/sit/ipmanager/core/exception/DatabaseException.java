package com.sit.ipmanager.core.exception;

/**
 * The error the application throws when something goes wrong with the database.
 *
 * <p>For example, it can be used when data cannot be saved, read, updated or
 * deleted. Using one exception type for these problems means the rest of the
 * application can recognize a storage failure without needing to know the
 * details of the database behind it.
 *
 * <p>This is an unchecked exception, because it extends
 * {@link RuntimeException}. Java does not force you to catch it or to add it
 * to a method's {@code throws} clause. If nothing catches it, it travels up
 * through the calling methods and can end the thread it is running on. Catch
 * it wherever you can sensibly recover, log the problem or tell the user.
 */
public class DatabaseException extends RuntimeException {

    /**
     * Creates a database exception with a description of what went wrong.
     *
     * <p>Use this when there is no other exception behind the failure.
     *
     * @param message a plain explanation of what failed; you can read it back
     *                later with {@link #getMessage()}
     */
    public DatabaseException(String message) {
        super(message);
    }

    /**
     * Creates a database exception that also remembers the original error.
     *
     * <p>Use this when you have caught a lower-level exception, such as a
     * {@code SQLException}, and want to throw this one in its place. Passing
     * the original along keeps its details in the stack trace, which makes
     * the real source of the problem much easier to find.
     *
     * @param message a plain explanation of what failed
     * @param cause   the original error that led to this one; you can read it
     *                back with {@link #getCause()}. It may be {@code null} if
     *                the cause is not known
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
