package com.example.elearning.repository;

import com.example.elearning.model.Course;
import com.example.elearning.model.Instructor;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Course database operations.
 */
@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByInstructor(Instructor instructor);

    List<Course> findByTitleContainingIgnoreCase(String keyword);
}
