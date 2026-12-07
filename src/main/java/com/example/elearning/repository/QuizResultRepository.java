package com.example.elearning.repository;

import com.example.elearning.model.Quiz;
import com.example.elearning.model.QuizResult;
import com.example.elearning.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for QuizResult database operations.
 */
@Repository
public interface QuizResultRepository extends JpaRepository<QuizResult, Long> {

    List<QuizResult> findByStudent(Student student);

    List<QuizResult> findByQuiz(Quiz quiz);
}
