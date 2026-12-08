package com.example.elearning.service;

import com.example.elearning.config.PasswordUtil;
import com.example.elearning.exception.DatabaseException;
import com.example.elearning.exception.InvalidLoginException;
import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Admin;
import com.example.elearning.model.Instructor;
import com.example.elearning.model.Student;
import com.example.elearning.model.User;
import com.example.elearning.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for user registration, login, and user management.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(String name, String email, String rawPassword, String role) {
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new InvalidSubmissionException("Name, email, and password are required.");
        }

        if (userRepository.existsByEmail(email.trim())) {
            throw new InvalidSubmissionException("An account with this email already exists.");
        }

        String hashedPassword = PasswordUtil.hashPassword(rawPassword);
        User user;

        if ("INSTRUCTOR".equalsIgnoreCase(role)) {
            user = new Instructor(name.trim(), email.trim(), hashedPassword);
        } else if ("STUDENT".equalsIgnoreCase(role)) {
            user = new Student(name.trim(), email.trim(), hashedPassword);
        } else {
            throw new InvalidSubmissionException("Choose Student or Instructor as the account type.");
        }

        return saveUser(user);
    }

    /** Creates the administrator account used by the startup initializer. */
    public User createAdmin(String name, String email, String rawPassword) {
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new InvalidSubmissionException("Admin name, email, and password are required.");
        }

        if (userRepository.existsByEmail(email.trim())) {
            throw new InvalidSubmissionException("An account with this email already exists.");
        }

        User admin = new Admin(name.trim(), email.trim(), PasswordUtil.hashPassword(rawPassword));
        return saveUser(admin);
    }

    private User saveUser(User user) {
        try {
            return userRepository.save(user);
        } catch (DataAccessException e) {
            throw new DatabaseException("Could not save user to database.", e);
        }
    }

    public User login(String email, String rawPassword) {
        User user = userRepository.findByEmail(email);
        if (user == null || !PasswordUtil.matches(rawPassword, user.getPassword())) {
            throw new InvalidLoginException("Invalid email or password.");
        }
        return user;
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public List<Student> getAllStudents() {
        return userRepository.findAllStudents();
    }

    public List<Instructor> getAllInstructors() {
        return userRepository.findAllInstructors();
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return;
        }

        if (user instanceof Admin && userRepository.countAdmins() <= 1) {
            throw new IllegalStateException("The last administrator account cannot be deleted.");
        }

        if (user instanceof Student) {
            entityManager.createNativeQuery("DELETE FROM submissions WHERE student_id = :userId")
                    .setParameter("userId", id).executeUpdate();
            entityManager.createNativeQuery("DELETE FROM quiz_results WHERE student_id = :userId")
                    .setParameter("userId", id).executeUpdate();
            entityManager.createNativeQuery("DELETE FROM lesson_progress WHERE student_id = :userId")
                    .setParameter("userId", id).executeUpdate();
            entityManager.createNativeQuery("DELETE FROM enrollments WHERE student_id = :userId")
                    .setParameter("userId", id).executeUpdate();
        } else if (user instanceof Instructor) {
            deleteInstructorCoursesAndStudentRecords(id);
        }

        userRepository.delete(user);
    }

    private void deleteInstructorCoursesAndStudentRecords(Long instructorId) {
        entityManager.createNativeQuery(
                "DELETE s FROM submissions s JOIN assignments a ON a.id = s.assignment_id "
                        + "JOIN courses c ON c.id = a.course_id WHERE c.instructor_id = :instructorId")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery(
                "DELETE qr FROM quiz_results qr JOIN quizzes q ON q.id = qr.quiz_id "
                        + "JOIN courses c ON c.id = q.course_id WHERE c.instructor_id = :instructorId")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery(
                "DELETE lp FROM lesson_progress lp JOIN lessons l ON l.id = lp.lesson_id "
                        + "JOIN courses c ON c.id = l.course_id WHERE c.instructor_id = :instructorId")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery(
                "DELETE qn FROM questions qn JOIN quizzes q ON q.id = qn.quiz_id "
                        + "JOIN courses c ON c.id = q.course_id WHERE c.instructor_id = :instructorId")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery(
                "DELETE e FROM enrollments e JOIN courses c ON c.id = e.course_id WHERE c.instructor_id = :instructorId")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery(
                "DELETE FROM assignments WHERE course_id IN (SELECT id FROM courses WHERE instructor_id = :instructorId)")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery(
                "DELETE FROM quizzes WHERE course_id IN (SELECT id FROM courses WHERE instructor_id = :instructorId)")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery(
                "DELETE FROM lessons WHERE course_id IN (SELECT id FROM courses WHERE instructor_id = :instructorId)")
                .setParameter("instructorId", instructorId).executeUpdate();
        entityManager.createNativeQuery("DELETE FROM courses WHERE instructor_id = :instructorId")
                .setParameter("instructorId", instructorId).executeUpdate();
    }

    public long countStudents() {
        return userRepository.countStudents();
    }

    public long countInstructors() {
        return userRepository.countInstructors();
    }

    public List<Admin> getAllAdmins() {
        return userRepository.findAllAdmins();
    }

    public long countAdmins() {
        return userRepository.countAdmins();
    }
}
