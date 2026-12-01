package com.sit.ipmanager.core.exception;

/**
 * Thrown when a network discovery or subnet scan operation fails unexpectedly.
 */
public class ScanException extends RuntimeException {

    public ScanException(String message) {
        super(message);
    }

    public ScanException(String message, Throwable cause) {
        super(message, cause);
    }
}
