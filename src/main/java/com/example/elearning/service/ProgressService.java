package com.example.elearning.service;

import com.example.elearning.model.Course;
import com.example.elearning.model.Lesson;
import com.example.elearning.model.LessonProgress;
import com.example.elearning.model.ProgressTrackable;
import com.example.elearning.model.Student;
import com.example.elearning.repository.LessonProgressRepository;
import com.example.elearning.repository.LessonRepository;
import org.springframework.stereotype.Service;

/**
 * Service layer for tracking lesson completion and calculating course progress.
 * Implements ProgressTrackable to demonstrate Java Interfaces in action.
 */
@Service
public class ProgressService implements ProgressTrackable {

    private final LessonProgressRepository lessonProgressRepository;
    private final LessonRepository lessonRepository;

    public ProgressService(LessonProgressRepository lessonProgressRepository, LessonRepository lessonRepository) {
        this.lessonProgressRepository = lessonProgressRepository;
        this.lessonRepository = lessonRepository;
    }

    public void markLessonCompleted(Student student, Lesson lesson) {
        LessonProgress existing = lessonProgressRepository.findByStudentAndLesson(student, lesson);
        if (existing == null) {
            LessonProgress progress = new LessonProgress(student, lesson, true);
            lessonProgressRepository.save(progress);
        } else if (!existing.isCompleted()) {
            existing.setCompleted(true);
            lessonProgressRepository.save(existing);
        }
    }

    public boolean isLessonCompleted(Student student, Lesson lesson) {
        LessonProgress progress = lessonProgressRepository.findByStudentAndLesson(student, lesson);
        return progress != null && progress.isCompleted();
    }

    public int getCompletedLessonCount(Student student, Course course) {
        return (int) lessonProgressRepository.countByStudentAndLessonCourseAndCompletedTrue(student, course);
    }

    public double getCourseProgress(Student student, Course course) {
        int totalLessons = (int) lessonRepository.countByCourse(course);
        int completedLessons = getCompletedLessonCount(student, course);
        return calculateProgress(completedLessons, totalLessons);
    }

    @Override
    public double calculateProgress(int completedLessons, int totalLessons) {
        if (totalLessons <= 0) {
            return 0.0;
        }
        double percentage = ((double) completedLessons / totalLessons) * 100.0;
        return Math.round(percentage);
    }
}
