package com.example.elearning.exception;

/**
 * Thrown when a requested Course ID does not exist in the database.
 */
public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(String message) {
        super(message);
    }
}
