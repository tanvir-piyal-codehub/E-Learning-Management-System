package com.example.elearning;

import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Assignment;
import com.example.elearning.model.Course;
import com.example.elearning.model.Question;
import com.example.elearning.model.Quiz;
import com.example.elearning.model.QuizResult;
import com.example.elearning.model.Student;
import com.example.elearning.model.Submission;
import com.example.elearning.repository.AssignmentRepository;
import com.example.elearning.repository.QuestionRepository;
import com.example.elearning.repository.QuizRepository;
import com.example.elearning.repository.QuizResultRepository;
import com.example.elearning.repository.SubmissionRepository;
import com.example.elearning.service.AssignmentService;
import com.example.elearning.service.QuizService;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QuizAssignmentServiceTests {

    private QuestionRepository questionRepository;
    private QuizResultRepository quizResultRepository;
    private SubmissionRepository submissionRepository;
    private QuizService quizService;
    private AssignmentService assignmentService;

    @BeforeEach
    void setUp() {
        questionRepository = mock(QuestionRepository.class);
        quizResultRepository = mock(QuizResultRepository.class);
        submissionRepository = mock(SubmissionRepository.class);
        quizService = new QuizService(mock(QuizRepository.class), questionRepository, quizResultRepository);
        assignmentService = new AssignmentService(mock(AssignmentRepository.class), submissionRepository);
    }

    @Test
    void scoresQuizAndSavesResult() {
        Course course = new Course("Java", "Basics", "Programming", null);
        Quiz quiz = new Quiz("OOP quiz", course);
        Student student = new Student("Sam", "sam@example.com", "hash");
        Question first = question(1L, "A");
        Question second = question(2L, "B");
        Question third = question(3L, "C");
        when(questionRepository.findByQuiz(quiz)).thenReturn(Arrays.asList(first, second, third));
        when(quizResultRepository.save(any(QuizResult.class))).thenAnswer(call -> call.getArgument(0));
        Map<Long, String> answers = new HashMap<>();
        answers.put(1L, "A");
        answers.put(2L, "D");
        answers.put(3L, "c");

        QuizResult result = quizService.submitQuiz(student, quiz, answers);

        assertEquals(2, result.getScore());
        assertEquals(3, result.getTotalQuestions());
        assertEquals(student, result.getStudent());
        verify(quizResultRepository).save(any(QuizResult.class));
    }

    @Test
    void rejectsBlankAssignmentSubmission() {
        Assignment assignment = new Assignment("Essay", "Write about OOP", LocalDate.now(), null);
        Student student = new Student("Sam", "sam@example.com", "hash");

        assertThrows(InvalidSubmissionException.class, () ->
                assignmentService.submitAssignment(assignment, student, "  "));
    }

    @Test
    void createsAssignmentSubmission() {
        Assignment assignment = new Assignment("Essay", "Write about OOP", LocalDate.now(), null);
        Student student = new Student("Sam", "sam@example.com", "hash");
        when(submissionRepository.findByAssignmentAndStudent(assignment, student)).thenReturn(null);
        when(submissionRepository.save(any(Submission.class))).thenAnswer(call -> call.getArgument(0));

        Submission submission = assignmentService.submitAssignment(assignment, student, " My answer ");

        assertEquals("My answer", submission.getSubmissionText());
        assertEquals(assignment, submission.getAssignment());
    }

    @Test
    void updatesExistingSubmission() {
        Assignment assignment = new Assignment("Essay", "Write about OOP", LocalDate.now(), null);
        Student student = new Student("Sam", "sam@example.com", "hash");
        Submission existing = new Submission(assignment, student, "Old answer", null);
        when(submissionRepository.findByAssignmentAndStudent(assignment, student)).thenReturn(existing);
        when(submissionRepository.save(any(Submission.class))).thenAnswer(call -> call.getArgument(0));

        Submission updated = assignmentService.submitAssignment(assignment, student, "New answer");

        assertEquals("New answer", updated.getSubmissionText());
        verify(submissionRepository).save(existing);
    }

    private Question question(Long id, String correctAnswer) {
        Question question = new Question("Question", "A", "B", "C", "D", correctAnswer, null);
        question.setId(id);
        return question;
    }
}
