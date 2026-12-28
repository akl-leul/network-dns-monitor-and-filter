package com.sit.ipmanager.core.exception;

/**
 * The error the application throws when scanning the network goes wrong.
 *
 * <p>A scan (also called discovery) is when the application looks through a
 * range of addresses to find out which devices are there. It can be used when
 * the scan itself cannot be carried out, for example because the network
 * adapter is unavailable or the requested range cannot be reached.
 *
 * <p>This is an unchecked exception, because it extends
 * {@link RuntimeException}. Java does not force you to catch it or to add it
 * to a method's {@code throws} clause. Catch it wherever you can do something
 * useful, such as logging the problem or letting the user try the scan again.
 */
public class ScanException extends RuntimeException {

    /**
     * Creates a scan exception with a description of what went wrong.
     *
     * <p>Use this when there is no other exception behind the failure.
     *
     * @param message a plain explanation of why the scan failed
     */
    public ScanException(String message) {
        super(message);
    }

    /**
     * Creates a scan exception that also remembers the original error.
     *
     * <p>Use this when you have caught a lower-level exception, such as an
     * {@code IOException}, and want to throw this one in its place. Keeping
     * the original error makes the real source of the problem much easier to
     * find.
     *
     * @param message a plain explanation of why the scan failed
     * @param cause   the original error that led to this one; it may be
     *                {@code null} if the cause is not known
     */
    public ScanException(String message, Throwable cause) {
        super(message, cause);
    }
}
