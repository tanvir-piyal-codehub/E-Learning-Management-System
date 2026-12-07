package com.example.elearning.repository;

import com.example.elearning.model.Course;
import com.example.elearning.model.Lesson;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Lesson database operations.
 */
@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseOrderByLessonOrderAsc(Course course);

    long countByCourse(Course course);
}
