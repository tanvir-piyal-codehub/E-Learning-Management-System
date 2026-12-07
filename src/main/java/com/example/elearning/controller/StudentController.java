package com.example.elearning.controller;

import com.example.elearning.exception.DuplicateEnrollmentException;
import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Assignment;
import com.example.elearning.model.Course;
import com.example.elearning.model.Enrollment;
import com.example.elearning.model.Lesson;
import com.example.elearning.model.Question;
import com.example.elearning.model.Quiz;
import com.example.elearning.model.QuizResult;
import com.example.elearning.model.Student;
import com.example.elearning.model.Submission;
import com.example.elearning.model.User;
import com.example.elearning.service.AssignmentService;
import com.example.elearning.service.CourseService;
import com.example.elearning.service.EnrollmentService;
import com.example.elearning.service.LessonService;
import com.example.elearning.service.ProgressService;
import com.example.elearning.service.QuizService;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles all Student pages and actions: browsing, enrolling, lessons,
 * progress tracking, quizzes, assignments, grades, and profile.
 */
@Controller
@RequestMapping("/student")
public class StudentController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final LessonService lessonService;
    private final ProgressService progressService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;

    public StudentController(CourseService courseService,
                             EnrollmentService enrollmentService,
                             LessonService lessonService,
                             ProgressService progressService,
                             QuizService quizService,
                             AssignmentService assignmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.lessonService = lessonService;
        this.progressService = progressService;
        this.quizService = quizService;
        this.assignmentService = assignmentService;
    }

    private Student getLoggedInStudent(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user instanceof Student) {
            return (Student) user;
        }
        return null;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student);
        List<QuizResult> quizResults = quizService.getResultsByStudent(student);
        List<Submission> submissions = assignmentService.getSubmissionsByStudent(student);

        model.addAttribute("student", student);
        model.addAttribute("enrolledCount", enrollments.size());
        model.addAttribute("quizCount", quizResults.size());
        model.addAttribute("submissionCount", submissions.size());
        return "student/dashboard";
    }

    @GetMapping("/courses")
    public String browseCourses(@RequestParam(required = false) String keyword,
                                HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        List<Course> courses = courseService.searchCourses(keyword);
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student);
        List<Long> enrolledCourseIds = new ArrayList<>();
        for (int i = 0; i < enrollments.size(); i++) {
            enrolledCourseIds.add(enrollments.get(i).getCourse().getId());
        }

        model.addAttribute("student", student);
        model.addAttribute("courses", courses);
        model.addAttribute("enrolledCourseIds", enrolledCourseIds);
        model.addAttribute("keyword", keyword);
        return "student/courses";
    }

    @GetMapping("/courses/{id}")
    public String courseDetails(@PathVariable Long id, HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Course course = courseService.getCourseById(id);
        boolean enrolled = enrollmentService.isEnrolled(student, course);
        List<Lesson> lessons = lessonService.getLessonsByCourse(course);
        List<Quiz> quizzes = quizService.getQuizzesByCourse(course);
        List<Assignment> assignments = assignmentService.getAssignmentsByCourse(course);

        Map<Long, Boolean> completedMap = new HashMap<>();
        for (int i = 0; i < lessons.size(); i++) {
            Lesson lesson = lessons.get(i);
            completedMap.put(lesson.getId(), progressService.isLessonCompleted(student, lesson));
        }

        double progress = enrolled ? progressService.getCourseProgress(student, course) : 0.0;

        model.addAttribute("student", student);
        model.addAttribute("course", course);
        model.addAttribute("enrolled", enrolled);
        model.addAttribute("lessons", lessons);
        model.addAttribute("completedMap", completedMap);
        model.addAttribute("progress", progress);
        model.addAttribute("quizzes", quizzes);
        model.addAttribute("assignments", assignments);
        return "student/course-details";
    }

    @PostMapping("/courses/{id}/enroll")
    public String enrollInCourse(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Course course = courseService.getCourseById(id);
        try {
            enrollmentService.enrollStudent(student, course);
            redirectAttributes.addFlashAttribute("success", "Successfully enrolled in " + course.getTitle() + "!");
        } catch (DuplicateEnrollmentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/courses/" + id;
    }

    @GetMapping("/my-courses")
    public String myCourses(HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student);
        Map<Long, Double> progressMap = new HashMap<>();
        for (int i = 0; i < enrollments.size(); i++) {
            Course course = enrollments.get(i).getCourse();
            progressMap.put(course.getId(), progressService.getCourseProgress(student, course));
        }

        model.addAttribute("student", student);
        model.addAttribute("enrollments", enrollments);
        model.addAttribute("progressMap", progressMap);
        return "student/my-courses";
    }

    @GetMapping("/lessons/{lessonId}")
    public String viewLesson(@PathVariable Long lessonId, HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Lesson lesson = lessonService.getLessonById(lessonId);
        if (!enrollmentService.isEnrolled(student, lesson.getCourse())) {
            return "redirect:/student/courses/" + lesson.getCourse().getId();
        }

        boolean completed = progressService.isLessonCompleted(student, lesson);
        model.addAttribute("student", student);
        model.addAttribute("lesson", lesson);
        model.addAttribute("completed", completed);
        return "student/lesson-view";
    }

    @PostMapping("/lessons/{lessonId}/complete")
    public String markLessonComplete(@PathVariable Long lessonId,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Lesson lesson = lessonService.getLessonById(lessonId);
        progressService.markLessonCompleted(student, lesson);
        redirectAttributes.addFlashAttribute("success", "Lesson '" + lesson.getTitle() + "' marked as completed!");
        return "redirect:/student/courses/" + lesson.getCourse().getId();
    }

    @GetMapping("/quizzes/{quizId}")
    public String takeQuiz(@PathVariable Long quizId, HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Quiz quiz = quizService.getQuizById(quizId);
        List<Question> questions = quizService.getQuestionsByQuiz(quiz);

        model.addAttribute("student", student);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        return "student/quiz-take";
    }

    @PostMapping("/quizzes/{quizId}/submit")
    public String submitQuiz(@PathVariable Long quizId,
                             @RequestParam Map<String, String> allParams,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Quiz quiz = quizService.getQuizById(quizId);
        Map<Long, String> answers = new HashMap<>();

        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith("question_")) {
                Long questionId = Long.parseLong(key.substring("question_".length()));
                answers.put(questionId, entry.getValue());
            }
        }

        QuizResult result = quizService.submitQuiz(student, quiz, answers);
        redirectAttributes.addFlashAttribute("success",
                "Quiz submitted! Your score: " + result.getScore() + " / " + result.getTotalQuestions());
        return "redirect:/student/quiz-results";
    }

    @GetMapping("/quiz-results")
    public String viewQuizResults(HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        List<QuizResult> results = quizService.getResultsByStudent(student);
        model.addAttribute("student", student);
        model.addAttribute("results", results);
        return "student/quiz-results";
    }

    @GetMapping("/assignments")
    public String viewAssignments(HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student);
        List<Assignment> assignments = new ArrayList<>();
        for (int i = 0; i < enrollments.size(); i++) {
            Course course = enrollments.get(i).getCourse();
            assignments.addAll(assignmentService.getAssignmentsByCourse(course));
        }

        List<Submission> submissions = assignmentService.getSubmissionsByStudent(student);
        Map<Long, Submission> submissionMap = new HashMap<>();
        for (int i = 0; i < submissions.size(); i++) {
            Submission sub = submissions.get(i);
            submissionMap.put(sub.getAssignment().getId(), sub);
        }

        model.addAttribute("student", student);
        model.addAttribute("assignments", assignments);
        model.addAttribute("submissionMap", submissionMap);
        return "student/assignments";
    }

    @GetMapping("/assignments/{assignmentId}")
    public String viewAssignmentDetail(@PathVariable Long assignmentId, HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        List<Submission> studentSubmissions = assignmentService.getSubmissionsByStudent(student);
        Submission existingSubmission = null;
        for (int i = 0; i < studentSubmissions.size(); i++) {
            if (studentSubmissions.get(i).getAssignment().getId().equals(assignmentId)) {
                existingSubmission = studentSubmissions.get(i);
                break;
            }
        }

        model.addAttribute("student", student);
        model.addAttribute("assignment", assignment);
        model.addAttribute("submission", existingSubmission);
        return "student/assignment-submit";
    }

    @PostMapping("/assignments/{assignmentId}/submit")
    public String submitAssignment(@PathVariable Long assignmentId,
                                   @RequestParam String submissionText,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }

        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        try {
            assignmentService.submitAssignment(assignment, student, submissionText);
            redirectAttributes.addFlashAttribute("success", "Assignment submitted successfully!");
        } catch (InvalidSubmissionException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/assignments/" + assignmentId;
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Student student = getLoggedInStudent(session);
        if (student == null) {
            return "redirect:/login";
        }
        model.addAttribute("student", student);
        return "student/profile";
    }
}
