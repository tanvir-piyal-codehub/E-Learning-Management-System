package com.example.elearning.controller;

import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Assignment;
import com.example.elearning.model.Course;
import com.example.elearning.model.Enrollment;
import com.example.elearning.model.Instructor;
import com.example.elearning.model.Lesson;
import com.example.elearning.model.Question;
import com.example.elearning.model.Quiz;
import com.example.elearning.model.Submission;
import com.example.elearning.model.User;
import com.example.elearning.service.AssignmentService;
import com.example.elearning.service.CourseService;
import com.example.elearning.service.EnrollmentService;
import com.example.elearning.service.LessonService;
import com.example.elearning.service.QuizService;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles all Instructor pages and actions: courses, lessons, quizzes,
 * questions, assignments, grading submissions, and course statistics.
 */
@Controller
@RequestMapping("/instructor")
public class InstructorController {

    private final CourseService courseService;
    private final LessonService lessonService;
    private final QuizService quizService;
    private final AssignmentService assignmentService;
    private final EnrollmentService enrollmentService;

    public InstructorController(CourseService courseService,
                                LessonService lessonService,
                                QuizService quizService,
                                AssignmentService assignmentService,
                                EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.lessonService = lessonService;
        this.quizService = quizService;
        this.assignmentService = assignmentService;
        this.enrollmentService = enrollmentService;
    }

    private Instructor getLoggedInInstructor(HttpSession session) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user instanceof Instructor) {
            return (Instructor) user;
        }
        return null;
    }

    private boolean ownsCourse(Instructor instructor, Long courseId) {
        Course course = courseService.getCourseById(courseId);
        return course.getInstructor() != null
                && instructor.getId().equals(course.getInstructor().getId());
    }

    private boolean ownsLesson(Instructor instructor, Long lessonId) {
        Lesson lesson = lessonService.getLessonById(lessonId);
        return ownsCourse(instructor, lesson.getCourse().getId());
    }

    private boolean ownsQuiz(Instructor instructor, Long quizId) {
        Quiz quiz = quizService.getQuizById(quizId);
        return ownsCourse(instructor, quiz.getCourse().getId());
    }

    private boolean ownsQuestion(Instructor instructor, Long questionId) {
        Question question = quizService.getQuestionById(questionId);
        return ownsQuiz(instructor, question.getQuiz().getId());
    }

    private boolean ownsAssignment(Instructor instructor, Long assignmentId) {
        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        return ownsCourse(instructor, assignment.getCourse().getId());
    }

    private boolean ownsSubmission(Instructor instructor, Long submissionId) {
        Submission submission = assignmentService.getSubmissionById(submissionId);
        return ownsAssignment(instructor, submission.getAssignment().getId());
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        List<Course> myCourses = courseService.getCoursesByInstructor(instructor);
        long totalEnrollments = 0;
        for (int i = 0; i < myCourses.size(); i++) {
            totalEnrollments += enrollmentService.countByCourse(myCourses.get(i));
        }

        model.addAttribute("instructor", instructor);
        model.addAttribute("courseCount", myCourses.size());
        model.addAttribute("totalEnrollments", totalEnrollments);
        model.addAttribute("courses", myCourses);
        return "instructor/dashboard";
    }

    @GetMapping("/courses")
    public String listCourses(HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        model.addAttribute("instructor", instructor);
        model.addAttribute("courses", courseService.getCoursesByInstructor(instructor));
        return "instructor/courses";
    }

    @GetMapping("/courses/new")
    public String showCreateCourseForm(HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        model.addAttribute("instructor", instructor);
        model.addAttribute("course", new Course());
        model.addAttribute("isEdit", false);
        return "instructor/course-form";
    }

    @PostMapping("/courses/save")
    public String saveCourse(@RequestParam(required = false) Long id,
                             @RequestParam String title,
                             @RequestParam String category,
                             @RequestParam String description,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        try {
            if (id != null) {
                if (!ownsCourse(instructor, id)) {
                    redirectAttributes.addFlashAttribute("error", "You can only edit your own courses.");
                    return "redirect:/instructor/courses";
                }
                courseService.updateCourse(id, title, description, category);
                redirectAttributes.addFlashAttribute("success", "Course updated successfully!");
            } else {
                courseService.createCourse(title, description, category, instructor);
                redirectAttributes.addFlashAttribute("success", "Course created successfully!");
            }
        } catch (InvalidSubmissionException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/instructor/courses/new";
        }
        return "redirect:/instructor/courses";
    }

    @GetMapping("/courses/{id}/edit")
    public String showEditCourseForm(@PathVariable Long id, HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsCourse(instructor, id)) {
            return "redirect:/instructor/courses";
        }

        model.addAttribute("instructor", instructor);
        model.addAttribute("course", courseService.getCourseById(id));
        model.addAttribute("isEdit", true);
        return "instructor/course-form";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsCourse(instructor, id)) {
            return "redirect:/instructor/courses";
        }

        try {
            courseService.deleteCourse(id);
            redirectAttributes.addFlashAttribute("success", "Course deleted.");
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("error",
                    "This course has lessons, enrollments, quizzes, assignments, or student work linked to it. "
                            + "Remove those records first, or keep the course to preserve student history.");
        }
        return "redirect:/instructor/courses";
    }

    @GetMapping("/courses/{id}/manage")
    public String manageCourse(@PathVariable Long id, HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        Course course = courseService.getCourseById(id);
        if (!ownsCourse(instructor, id)) {
            return "redirect:/instructor/courses";
        }
        List<Lesson> lessons = lessonService.getLessonsByCourse(course);
        List<Quiz> quizzes = quizService.getQuizzesByCourse(course);
        List<Assignment> assignments = assignmentService.getAssignmentsByCourse(course);
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByCourse(course);

        model.addAttribute("instructor", instructor);
        model.addAttribute("course", course);
        model.addAttribute("lessons", lessons);
        model.addAttribute("quizzes", quizzes);
        model.addAttribute("assignments", assignments);
        model.addAttribute("enrollments", enrollments);
        return "instructor/course-manage";
    }

    // --- LESSON MANAGEMENT ---

    @PostMapping("/courses/{courseId}/lessons/add")
    public String addLesson(@PathVariable Long courseId,
                            @RequestParam String title,
                            @RequestParam int lessonOrder,
                            @RequestParam String content,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsCourse(instructor, courseId)) {
            return "redirect:/instructor/courses";
        }

        Course course = courseService.getCourseById(courseId);
        lessonService.addLesson(title, content, lessonOrder, course);
        redirectAttributes.addFlashAttribute("success", "Lesson added!");
        return "redirect:/instructor/courses/" + courseId + "/manage";
    }

    @GetMapping("/lessons/{lessonId}/edit")
    public String showEditLessonForm(@PathVariable Long lessonId, HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsLesson(instructor, lessonId)) {
            return "redirect:/instructor/courses";
        }

        model.addAttribute("instructor", instructor);
        model.addAttribute("lesson", lessonService.getLessonById(lessonId));
        return "instructor/lesson-edit";
    }

    @PostMapping("/lessons/{lessonId}/update")
    public String updateLesson(@PathVariable Long lessonId,
                               @RequestParam String title,
                               @RequestParam int lessonOrder,
                               @RequestParam String content,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsLesson(instructor, lessonId)) {
            return "redirect:/instructor/courses";
        }

        Lesson updated = lessonService.updateLesson(lessonId, title, content, lessonOrder);
        redirectAttributes.addFlashAttribute("success", "Lesson updated!");
        return "redirect:/instructor/courses/" + updated.getCourse().getId() + "/manage";
    }

    @PostMapping("/lessons/{lessonId}/delete")
    public String deleteLesson(@PathVariable Long lessonId,
                               @RequestParam Long courseId,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsLesson(instructor, lessonId)) {
            return "redirect:/instructor/courses";
        }

        lessonService.deleteLesson(lessonId);
        redirectAttributes.addFlashAttribute("success", "Lesson deleted.");
        return "redirect:/instructor/courses/" + courseId + "/manage";
    }

    // --- QUIZ & QUESTION MANAGEMENT ---

    @PostMapping("/courses/{courseId}/quizzes/add")
    public String addQuiz(@PathVariable Long courseId,
                          @RequestParam String title,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsCourse(instructor, courseId)) {
            return "redirect:/instructor/courses";
        }

        Course course = courseService.getCourseById(courseId);
        quizService.createQuiz(title, course);
        redirectAttributes.addFlashAttribute("success", "Quiz created!");
        return "redirect:/instructor/courses/" + courseId + "/manage";
    }

    @GetMapping("/quizzes/{quizId}/manage")
    public String manageQuiz(@PathVariable Long quizId, HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        Quiz quiz = quizService.getQuizById(quizId);
        if (!ownsQuiz(instructor, quizId)) {
            return "redirect:/instructor/courses";
        }
        List<Question> questions = quizService.getQuestionsByQuiz(quiz);

        model.addAttribute("instructor", instructor);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        return "instructor/quiz-manage";
    }

    @PostMapping("/quizzes/{quizId}/questions/add")
    public String addQuestion(@PathVariable Long quizId,
                              @RequestParam String questionText,
                              @RequestParam String optionA,
                              @RequestParam String optionB,
                              @RequestParam String optionC,
                              @RequestParam String optionD,
                              @RequestParam String correctAnswer,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsQuiz(instructor, quizId)) {
            return "redirect:/instructor/courses";
        }

        Quiz quiz = quizService.getQuizById(quizId);
        quizService.addQuestion(questionText, optionA, optionB, optionC, optionD, correctAnswer, quiz);
        redirectAttributes.addFlashAttribute("success", "Question added!");
        return "redirect:/instructor/quizzes/" + quizId + "/manage";
    }

    @GetMapping("/questions/{questionId}/edit")
    public String showEditQuestionForm(@PathVariable Long questionId, HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsQuestion(instructor, questionId)) {
            return "redirect:/instructor/courses";
        }

        model.addAttribute("instructor", instructor);
        model.addAttribute("question", quizService.getQuestionById(questionId));
        return "instructor/question-edit";
    }

    @PostMapping("/questions/{questionId}/update")
    public String updateQuestion(@PathVariable Long questionId,
                                 @RequestParam String questionText,
                                 @RequestParam String optionA,
                                 @RequestParam String optionB,
                                 @RequestParam String optionC,
                                 @RequestParam String optionD,
                                 @RequestParam String correctAnswer,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsQuestion(instructor, questionId)) {
            return "redirect:/instructor/courses";
        }

        Question updated = quizService.updateQuestion(
                questionId, questionText, optionA, optionB, optionC, optionD, correctAnswer);
        redirectAttributes.addFlashAttribute("success", "Question updated!");
        return "redirect:/instructor/quizzes/" + updated.getQuiz().getId() + "/manage";
    }

    @PostMapping("/questions/{questionId}/delete")
    public String deleteQuestion(@PathVariable Long questionId,
                                 @RequestParam Long quizId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsQuestion(instructor, questionId)) {
            return "redirect:/instructor/courses";
        }

        quizService.deleteQuestion(questionId);
        redirectAttributes.addFlashAttribute("success", "Question deleted.");
        return "redirect:/instructor/quizzes/" + quizId + "/manage";
    }

    // --- ASSIGNMENT & SUBMISSION GRADING ---

    @PostMapping("/courses/{courseId}/assignments/add")
    public String addAssignment(@PathVariable Long courseId,
                                @RequestParam String title,
                                @RequestParam String description,
                                @RequestParam String deadline,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsCourse(instructor, courseId)) {
            return "redirect:/instructor/courses";
        }

        Course course = courseService.getCourseById(courseId);
        LocalDate dueDate = LocalDate.parse(deadline);
        assignmentService.createAssignment(title, description, dueDate, course);
        redirectAttributes.addFlashAttribute("success", "Assignment created!");
        return "redirect:/instructor/courses/" + courseId + "/manage";
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    public String viewSubmissions(@PathVariable Long assignmentId, HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsAssignment(instructor, assignmentId)) {
            return "redirect:/instructor/courses";
        }

        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        List<Submission> submissions = assignmentService.getSubmissionsByAssignment(assignment);

        model.addAttribute("instructor", instructor);
        model.addAttribute("assignment", assignment);
        model.addAttribute("submissions", submissions);
        return "instructor/assignment-submissions";
    }

    @PostMapping("/submissions/{submissionId}/grade")
    public String gradeSubmission(@PathVariable Long submissionId,
                                  @RequestParam String grade,
                                  @RequestParam String feedback,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }

        if (!ownsSubmission(instructor, submissionId)) {
            return "redirect:/instructor/courses";
        }

        Submission graded = assignmentService.gradeSubmission(submissionId, grade, feedback);
        redirectAttributes.addFlashAttribute("success", "Submission graded!");
        return "redirect:/instructor/assignments/" + graded.getAssignment().getId() + "/submissions";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Instructor instructor = getLoggedInInstructor(session);
        if (instructor == null) {
            return "redirect:/login";
        }
        model.addAttribute("instructor", instructor);
        return "instructor/profile";
    }
}
