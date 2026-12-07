package com.sit.ipmanager.core.exception;

/** Unchecked exception thrown when importing CSV or log files fails. */
public class ImportException extends RuntimeException {

    public ImportException(String message) {
        super(message);
    }

    public ImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
