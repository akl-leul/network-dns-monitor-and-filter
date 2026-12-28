package com.sit.ipmanager.core.exception;

/**
 * Unchecked runtime exception thrown when a network discovery or subnet scan
 * fails unexpectedly.
 *
 * <p>Extending {@link RuntimeException} allows scan errors (such as timeouts,
 * unreachable ranges, or adapter failures) to propagate up to higher layers
 * without forcing every intermediate method to declare checked exceptions.
 */
public class ScanException extends RuntimeException {

    /**
     * Creates a new scan exception with a human-readable explanation of what
     * went wrong during discovery.
     *
     * @param message details describing the scan failure
     */
    public ScanException(String message) {
        super(message);
    }

    /**
     * Creates a new scan exception with an explanation and the underlying error
     * that triggered the failure.
     *
     * @param message details describing the scan failure
     * @param cause the lower-level exception that caused this scan failure
     */
    public ScanException(String message, Throwable cause) {
        super(message, cause);
    }
}
