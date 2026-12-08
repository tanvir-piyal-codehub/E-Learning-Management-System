package com.example.elearning.service;

import com.example.elearning.exception.CourseNotFoundException;
import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Course;
import com.example.elearning.model.Instructor;
import com.example.elearning.repository.CourseRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for creating, editing, deleting, and searching Courses.
 */
@Service
public class CourseService {

    private final CourseRepository courseRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public Course createCourse(String title, String description, String category, Instructor instructor) {
        if (title == null || title.trim().isEmpty() || category == null || category.trim().isEmpty()) {
            throw new InvalidSubmissionException("Course title and category are required.");
        }
        Course course = new Course(title.trim(), description, category.trim(), instructor);
        return courseRepository.save(course);
    }

    public Course updateCourse(Long id, String title, String description, String category) {
        if (title == null || title.trim().isEmpty() || category == null || category.trim().isEmpty()) {
            throw new InvalidSubmissionException("Course title and category are required.");
        }
        Course course = getCourseById(id);
        course.setTitle(title.trim());
        course.setDescription(description);
        course.setCategory(category.trim());
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        // Remove dependent student records and course content in foreign-key order.
        entityManager.createNativeQuery(
                "DELETE s FROM submissions s JOIN assignments a ON a.id = s.assignment_id WHERE a.course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        entityManager.createNativeQuery(
                "DELETE qr FROM quiz_results qr JOIN quizzes q ON q.id = qr.quiz_id WHERE q.course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        entityManager.createNativeQuery(
                "DELETE lp FROM lesson_progress lp JOIN lessons l ON l.id = lp.lesson_id WHERE l.course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        entityManager.createNativeQuery(
                "DELETE qn FROM questions qn JOIN quizzes q ON q.id = qn.quiz_id WHERE q.course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        entityManager.createNativeQuery("DELETE FROM enrollments WHERE course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        entityManager.createNativeQuery("DELETE FROM assignments WHERE course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        entityManager.createNativeQuery("DELETE FROM quizzes WHERE course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        entityManager.createNativeQuery("DELETE FROM lessons WHERE course_id = :courseId")
                .setParameter("courseId", id)
                .executeUpdate();
        courseRepository.deleteById(id);
    }

    public Course getCourseById(Long id) {
        Course course = courseRepository.findById(id).orElse(null);
        if (course == null) {
            throw new CourseNotFoundException("Course not found with ID: " + id);
        }
        return course;
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public List<Course> getCoursesByInstructor(Instructor instructor) {
        return courseRepository.findByInstructor(instructor);
    }

    public List<Course> searchCourses(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return courseRepository.findAll();
        }
        return courseRepository.findByTitleContainingIgnoreCase(keyword.trim());
    }

    public long countCourses() {
        return courseRepository.count();
    }
}
