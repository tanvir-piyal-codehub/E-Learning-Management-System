package com.example.elearning;

import com.example.elearning.config.PasswordUtil;
import com.example.elearning.exception.DatabaseException;
import com.example.elearning.exception.InvalidLoginException;
import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.Student;
import com.example.elearning.model.User;
import com.example.elearning.repository.UserRepository;
import com.example.elearning.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

class UserServiceTests {

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository);
    }

    @Test
    void registersStudentAndHashesPassword() {
        when(userRepository.existsByEmail("sam@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        User user = userService.registerUser(" Sam ", "sam@example.com", "secret", "STUDENT");

        assertTrue(user instanceof Student);
        assertEquals("Sam", user.getName());
        assertNotEquals("secret", user.getPassword());
        assertTrue(PasswordUtil.matches("secret", user.getPassword()));
    }

    @Test
    void rejectsDuplicateRegistration() {
        when(userRepository.existsByEmail("sam@example.com")).thenReturn(true);

        assertThrows(InvalidSubmissionException.class, () ->
                userService.registerUser("Sam", "sam@example.com", "secret", "STUDENT"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void rejectsBlankRegistrationFields() {
        assertThrows(InvalidSubmissionException.class, () ->
                userService.registerUser(" ", "sam@example.com", "secret", "STUDENT"));
    }

    @Test
    void publicRegistrationCannotCreateAdminAccounts() {
        when(userRepository.existsByEmail("sam@example.com")).thenReturn(false);

        assertThrows(InvalidSubmissionException.class, () ->
                userService.registerUser("Sam", "sam@example.com", "secret", "ADMIN"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void acceptsCorrectLoginPassword() {
        Student student = new Student("Sam", "sam@example.com", PasswordUtil.hashPassword("secret"));
        when(userRepository.findByEmail("sam@example.com")).thenReturn(student);

        User loggedIn = userService.login("sam@example.com", "secret");

        assertEquals(student, loggedIn);
    }

    @Test
    void rejectsWrongLoginPassword() {
        Student student = new Student("Sam", "sam@example.com", PasswordUtil.hashPassword("secret"));
        when(userRepository.findByEmail("sam@example.com")).thenReturn(student);

        assertThrows(InvalidLoginException.class, () ->
                userService.login("sam@example.com", "wrong"));
    }

    @Test
    void wrapsDatabaseFailureDuringRegistration() {
        when(userRepository.existsByEmail("sam@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenThrow(new DataAccessResourceFailureException("database unavailable"));

        assertThrows(DatabaseException.class, () ->
                userService.registerUser("Sam", "sam@example.com", "secret", "STUDENT"));
    }
}
