package com.example.elearning;

import com.example.elearning.exception.DuplicateEnrollmentException;
import com.example.elearning.model.Course;
import com.example.elearning.model.Enrollment;
import com.example.elearning.model.Lesson;
import com.example.elearning.model.LessonProgress;
import com.example.elearning.model.Student;
import com.example.elearning.repository.EnrollmentRepository;
import com.example.elearning.repository.LessonProgressRepository;
import com.example.elearning.repository.LessonRepository;
import com.example.elearning.service.EnrollmentService;
import com.example.elearning.service.ProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EnrollmentProgressTests {

    private EnrollmentRepository enrollmentRepository;
    private LessonProgressRepository progressRepository;
    private LessonRepository lessonRepository;
    private EnrollmentService enrollmentService;
    private ProgressService progressService;

    @BeforeEach
    void setUp() {
        enrollmentRepository = mock(EnrollmentRepository.class);
        progressRepository = mock(LessonProgressRepository.class);
        lessonRepository = mock(LessonRepository.class);
        enrollmentService = new EnrollmentService(enrollmentRepository);
        progressService = new ProgressService(progressRepository, lessonRepository);
    }

    @Test
    void createsEnrollmentWhenStudentIsNotAlreadyEnrolled() {
        Student student = new Student("Sam", "sam@example.com", "hash");
        Course course = new Course("Java", "Basics", "Programming", null);
        when(enrollmentRepository.existsByStudentAndCourse(student, course)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(call -> call.getArgument(0));

        Enrollment enrollment = enrollmentService.enrollStudent(student, course);

        assertEquals(student, enrollment.getStudent());
        assertEquals(course, enrollment.getCourse());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void rejectsDuplicateEnrollment() {
        Student student = new Student("Sam", "sam@example.com", "hash");
        Course course = new Course("Java", "Basics", "Programming", null);
        when(enrollmentRepository.existsByStudentAndCourse(student, course)).thenReturn(true);

        assertThrows(DuplicateEnrollmentException.class, () ->
                enrollmentService.enrollStudent(student, course));
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void calculatesCourseProgressAsPercentage() {
        assertEquals(60.0, progressService.calculateProgress(3, 5));
    }

    @Test
    void returnsZeroProgressWhenCourseHasNoLessons() {
        assertEquals(0.0, progressService.calculateProgress(0, 0));
    }

    @Test
    void doesNotCreateDuplicateLessonProgressWhenMarkedTwice() {
        Student student = new Student("Sam", "sam@example.com", "hash");
        Course course = new Course("Java", "Basics", "Programming", null);
        Lesson lesson = new Lesson("Classes", "Lesson text", 1, course);
        LessonProgress savedProgress = new LessonProgress(student, lesson, true);
        when(progressRepository.findByStudentAndLesson(student, lesson))
                .thenReturn(null)
                .thenReturn(savedProgress);

        progressService.markLessonCompleted(student, lesson);
        progressService.markLessonCompleted(student, lesson);

        verify(progressRepository).save(any(LessonProgress.class));
    }
}
