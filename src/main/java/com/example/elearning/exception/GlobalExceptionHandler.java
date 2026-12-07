package com.example.elearning.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Global exception handler that catches unhandled exceptions across all controllers
 * and displays a friendly error page instead of raw stack traces.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CourseNotFoundException.class)
    public String handleCourseNotFound(CourseNotFoundException ex, Model model) {
        model.addAttribute("errorTitle", "Course Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(DuplicateEnrollmentException.class)
    public String handleDuplicateEnrollment(DuplicateEnrollmentException ex, Model model) {
        model.addAttribute("errorTitle", "Already Enrolled");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(InvalidSubmissionException.class)
    public String handleInvalidSubmission(InvalidSubmissionException ex, Model model) {
        model.addAttribute("errorTitle", "Invalid Input or Submission");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(InvalidLoginException.class)
    public String handleInvalidLogin(InvalidLoginException ex, Model model) {
        model.addAttribute("errorTitle", "Login Failed");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler({DatabaseException.class, DataAccessException.class})
    public String handleDatabaseError(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Database Error");
        model.addAttribute("errorMessage", "A database error occurred. Please try again later.");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralError(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }
}
