package com.example.elearning.exception;

/**
 * Thrown when a user provides an incorrect email or password during login.
 */
public class InvalidLoginException extends RuntimeException {

    public InvalidLoginException(String message) {
        super(message);
    }
}
