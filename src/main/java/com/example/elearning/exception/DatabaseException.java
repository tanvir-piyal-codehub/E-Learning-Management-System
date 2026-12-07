package com.example.elearning.exception;

/**
 * Thrown when a database operation fails unexpectedly.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
