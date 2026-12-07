package com.example.elearning.repository;

import com.example.elearning.model.Course;
import com.example.elearning.model.Lesson;
import com.example.elearning.model.LessonProgress;
import com.example.elearning.model.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for tracking completed lessons per student.
 */
@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    LessonProgress findByStudentAndLesson(Student student, Lesson lesson);

    List<LessonProgress> findByStudentAndLessonCourse(Student student, Course course);

    long countByStudentAndLessonCourseAndCompletedTrue(Student student, Course course);
}
