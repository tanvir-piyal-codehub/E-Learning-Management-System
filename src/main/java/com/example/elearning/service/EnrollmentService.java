package com.example.elearning.service;

import com.example.elearning.exception.DuplicateEnrollmentException;
import com.example.elearning.model.Course;
import com.example.elearning.model.Enrollment;
import com.example.elearning.model.Student;
import com.example.elearning.repository.EnrollmentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service layer for managing student course enrollments.
 */
@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    public Enrollment enrollStudent(Student student, Course course) {
        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            throw new DuplicateEnrollmentException("You are already enrolled in " + course.getTitle() + ".");
        }
        Enrollment enrollment = new Enrollment(student, course, LocalDate.now());
        return enrollmentRepository.save(enrollment);
    }

    public boolean isEnrolled(Student student, Course course) {
        return enrollmentRepository.existsByStudentAndCourse(student, course);
    }

    public List<Enrollment> getEnrollmentsByStudent(Student student) {
        return enrollmentRepository.findByStudent(student);
    }

    public List<Enrollment> getEnrollmentsByCourse(Course course) {
        return enrollmentRepository.findByCourse(course);
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    public long countEnrollments() {
        return enrollmentRepository.count();
    }

    public long countByCourse(Course course) {
        return enrollmentRepository.countByCourse(course);
    }
}
