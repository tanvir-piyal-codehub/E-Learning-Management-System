package com.example.elearning.service;

import com.example.elearning.model.Course;
import com.example.elearning.model.Question;
import com.example.elearning.model.Quiz;
import com.example.elearning.model.QuizResult;
import com.example.elearning.model.Student;
import com.example.elearning.repository.QuestionRepository;
import com.example.elearning.repository.QuizRepository;
import com.example.elearning.repository.QuizResultRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Service layer for creating quizzes, managing questions, and grading student quiz attempts.
 */
@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizResultRepository quizResultRepository;

    public QuizService(QuizRepository quizRepository,
                       QuestionRepository questionRepository,
                       QuizResultRepository quizResultRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.quizResultRepository = quizResultRepository;
    }

    public Quiz createQuiz(String title, Course course) {
        Quiz quiz = new Quiz(title, course);
        return quizRepository.save(quiz);
    }

    public List<Quiz> getQuizzesByCourse(Course course) {
        return quizRepository.findByCourse(course);
    }

    public Quiz getQuizById(Long id) {
        Quiz quiz = quizRepository.findById(id).orElse(null);
        if (quiz == null) {
            throw new RuntimeException("Quiz not found with ID: " + id);
        }
        return quiz;
    }

    public Question addQuestion(String questionText, String optionA, String optionB,
                                String optionC, String optionD, String correctAnswer, Quiz quiz) {
        Question question = new Question(questionText, optionA, optionB, optionC, optionD, correctAnswer, quiz);
        return questionRepository.save(question);
    }

    public Question updateQuestion(Long id, String questionText, String optionA, String optionB,
                                   String optionC, String optionD, String correctAnswer) {
        Question question = getQuestionById(id);
        question.setQuestionText(questionText);
        question.setOptionA(optionA);
        question.setOptionB(optionB);
        question.setOptionC(optionC);
        question.setOptionD(optionD);
        question.setCorrectAnswer(correctAnswer);
        return questionRepository.save(question);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }

    public Question getQuestionById(Long id) {
        Question question = questionRepository.findById(id).orElse(null);
        if (question == null) {
            throw new RuntimeException("Question not found with ID: " + id);
        }
        return question;
    }

    public List<Question> getQuestionsByQuiz(Quiz quiz) {
        return questionRepository.findByQuiz(quiz);
    }

    public QuizResult submitQuiz(Student student, Quiz quiz, Map<Long, String> submittedAnswers) {
        List<Question> questions = questionRepository.findByQuiz(quiz);
        int score = 0;

        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            String chosenAnswer = submittedAnswers.get(q.getId());
            if (chosenAnswer != null && chosenAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                score++;
            }
        }

        QuizResult result = new QuizResult(student, quiz, score, questions.size(), LocalDateTime.now());
        return quizResultRepository.save(result);
    }

    public List<QuizResult> getResultsByStudent(Student student) {
        return quizResultRepository.findByStudent(student);
    }
}
