package com.example.elearning.service;

import com.example.elearning.model.Course;
import com.example.elearning.model.Lesson;
import com.example.elearning.repository.LessonRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service layer for managing ordered Lessons inside a Course.
 */
@Service
public class LessonService {

    private final LessonRepository lessonRepository;

    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public Lesson addLesson(String title, String content, int lessonOrder, Course course) {
        Lesson lesson = new Lesson(title, content, lessonOrder, course);
        return lessonRepository.save(lesson);
    }

    public Lesson updateLesson(Long id, String title, String content, int lessonOrder) {
        Lesson lesson = getLessonById(id);
        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setLessonOrder(lessonOrder);
        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    public List<Lesson> getLessonsByCourse(Course course) {
        return lessonRepository.findByCourseOrderByLessonOrderAsc(course);
    }

    public Lesson getLessonById(Long id) {
        Lesson lesson = lessonRepository.findById(id).orElse(null);
        if (lesson == null) {
            throw new RuntimeException("Lesson not found with ID: " + id);
        }
        return lesson;
    }

    public long countLessonsByCourse(Course course) {
        return lessonRepository.countByCourse(course);
    }
}
