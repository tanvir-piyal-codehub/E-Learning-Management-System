package com.example.elearning.model;

/**
 * Contract for calculating learning progress percentage.
 * Demonstrates the OOP Interface concept.
 */
public interface ProgressTrackable {

    double calculateProgress(int completedLessons, int totalLessons);
}
