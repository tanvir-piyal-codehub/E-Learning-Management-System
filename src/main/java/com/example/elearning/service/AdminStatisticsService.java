package com.example.elearning.service;

import jakarta.annotation.PreDestroy;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.springframework.stereotype.Service;

/** Creates a simple system report away from the web request thread. */
@Service
public class AdminStatisticsService {

    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    // ExecutorService owns a worker thread that can do work in the background.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private volatile String status = "No report has been generated yet.";
    private volatile String report = "";
    private Future<?> reportTask;

    public AdminStatisticsService(UserService userService,
                                  CourseService courseService,
                                  EnrollmentService enrollmentService) {
        this.userService = userService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    /** Starts a report unless the previous report is still running. */
    public synchronized Future<?> generateReport() {
        if (reportTask != null && !reportTask.isDone()) {
            return reportTask;
        }

        status = "Report is being generated...";
        reportTask = executor.submit(() -> {
            try {
                long students = userService.countStudents();
                long instructors = userService.countInstructors();
                long courses = courseService.countCourses();
                long enrollments = enrollmentService.countEnrollments();

                report = "Students: " + students
                        + "\nInstructors: " + instructors
                        + "\nCourses: " + courses
                        + "\nEnrollments: " + enrollments;
                status = "Report generated successfully.";
            } catch (RuntimeException exception) {
                report = "The report could not be generated. Please try again.";
                status = "Report generation failed.";
            }
        });
        return reportTask;
    }

    public boolean isRunning() {
        return reportTask != null && !reportTask.isDone();
    }

    public String getStatus() {
        return status;
    }

    public String getReport() {
        return report;
    }

    // Stop the worker thread cleanly when Spring shuts down the application.
    @PreDestroy
    public void stopWorker() {
        executor.shutdown();
    }
}
