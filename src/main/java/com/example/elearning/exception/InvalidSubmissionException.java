package com.example.elearning.exception;

/**
 * Thrown when an assignment submission or form input is invalid or empty.
 */
public class InvalidSubmissionException extends RuntimeException {

    public InvalidSubmissionException(String message) {
        super(message);
    }
}
