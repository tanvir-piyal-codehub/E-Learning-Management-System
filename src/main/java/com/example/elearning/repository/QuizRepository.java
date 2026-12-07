package com.example.elearning.repository;

import com.example.elearning.model.Course;
import com.example.elearning.model.Quiz;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Quiz database operations.
 */
@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {

    List<Quiz> findByCourse(Course course);
}
