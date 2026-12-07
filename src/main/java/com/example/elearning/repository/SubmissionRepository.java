package com.example.elearning.repository;

import com.example.elearning.model.Assignment;
import com.example.elearning.model.Student;
import com.example.elearning.model.Submission;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Submission database operations.
 */
@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findByAssignment(Assignment assignment);

    List<Submission> findByStudent(Student student);

    Submission findByAssignmentAndStudent(Assignment assignment, Student student);
}
