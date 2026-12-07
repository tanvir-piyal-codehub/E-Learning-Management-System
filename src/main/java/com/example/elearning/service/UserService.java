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
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

/**
 * Service layer for user registration, login, and user management.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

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

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public long countStudents() {
        return userRepository.countStudents();
    }

    public long countInstructors() {
        return userRepository.countInstructors();
    }
}
