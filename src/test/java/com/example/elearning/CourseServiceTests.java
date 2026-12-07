package com.example.elearning;

import com.example.elearning.exception.CourseNotFoundException;
import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Course;
import com.example.elearning.model.Instructor;
import com.example.elearning.repository.CourseRepository;
import com.example.elearning.service.CourseService;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CourseServiceTests {

    private CourseRepository courseRepository;
    private CourseService courseService;

    @BeforeEach
    void setUp() {
        courseRepository = mock(CourseRepository.class);
        courseService = new CourseService(courseRepository);
    }

    @Test
    void createsCourseAndTrimsTitleAndCategory() {
        Instructor instructor = new Instructor("Lee", "lee@example.com", "hash");
        when(courseRepository.save(any(Course.class))).thenAnswer(call -> call.getArgument(0));

        Course course = courseService.createCourse(" Java ", "Basics", " Programming ", instructor);

        assertEquals("Java", course.getTitle());
        assertEquals("Programming", course.getCategory());
        assertEquals(instructor, course.getInstructor());
    }

    @Test
    void rejectsCourseWithoutTitle() {
        assertThrows(InvalidSubmissionException.class, () ->
                courseService.createCourse(" ", "Basics", "Programming", null));
    }

    @Test
    void updatesCourseFields() {
        Course course = new Course("Old title", "Old description", "Old", null);
        when(courseRepository.findById(7L)).thenReturn(Optional.of(course));
        when(courseRepository.save(any(Course.class))).thenAnswer(call -> call.getArgument(0));

        Course updated = courseService.updateCourse(7L, " New title ", "New description", "New category");

        assertEquals("New title", updated.getTitle());
        assertEquals("New description", updated.getDescription());
        assertEquals("New category", updated.getCategory());
    }

    @Test
    void reportsMissingCourse() {
        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CourseNotFoundException.class, () -> courseService.getCourseById(99L));
    }

    @Test
    void searchesUsingTrimmedKeyword() {
        courseService.searchCourses(" Java ");

        verify(courseRepository).findByTitleContainingIgnoreCase("Java");
    }
}
