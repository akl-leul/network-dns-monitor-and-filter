package com.sit.ipmanager.core.exception;

/** Unchecked exception thrown when a database or persistence operation fails. */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
