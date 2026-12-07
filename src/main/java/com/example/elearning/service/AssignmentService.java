package com.example.elearning.service;

import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Assignment;
import com.example.elearning.model.Course;
import com.example.elearning.model.Student;
import com.example.elearning.model.Submission;
import com.example.elearning.repository.AssignmentRepository;
import com.example.elearning.repository.SubmissionRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service layer for creating assignments, submitting answers, and grading submissions.
 */
@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             SubmissionRepository submissionRepository) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
    }

    public Assignment createAssignment(String title, String description, LocalDate deadline, Course course) {
        Assignment assignment = new Assignment(title, description, deadline, course);
        return assignmentRepository.save(assignment);
    }

    public List<Assignment> getAssignmentsByCourse(Course course) {
        return assignmentRepository.findByCourse(course);
    }

    public Assignment getAssignmentById(Long id) {
        Assignment assignment = assignmentRepository.findById(id).orElse(null);
        if (assignment == null) {
            throw new RuntimeException("Assignment not found with ID: " + id);
        }
        return assignment;
    }

    public Submission submitAssignment(Assignment assignment, Student student, String submissionText) {
        if (submissionText == null || submissionText.trim().isEmpty()) {
            throw new InvalidSubmissionException("Submission text cannot be empty.");
        }

        Submission existing = submissionRepository.findByAssignmentAndStudent(assignment, student);
        if (existing != null) {
            existing.setSubmissionText(submissionText.trim());
            existing.setSubmissionDate(LocalDateTime.now());
            return submissionRepository.save(existing);
        }

        Submission submission = new Submission(assignment, student, submissionText.trim(), LocalDateTime.now());
        return submissionRepository.save(submission);
    }

    public List<Submission> getSubmissionsByAssignment(Assignment assignment) {
        return submissionRepository.findByAssignment(assignment);
    }

    public List<Submission> getSubmissionsByStudent(Student student) {
        return submissionRepository.findByStudent(student);
    }

    public Submission getSubmissionById(Long id) {
        Submission submission = submissionRepository.findById(id).orElse(null);
        if (submission == null) {
            throw new RuntimeException("Submission not found with ID: " + id);
        }
        return submission;
    }

    public Submission gradeSubmission(Long submissionId, String grade, String feedback) {
        Submission submission = getSubmissionById(submissionId);
        submission.setGrade(grade);
        submission.setFeedback(feedback);
        return submissionRepository.save(submission);
    }
}
