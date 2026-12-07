package com.example.elearning.config;

import com.example.elearning.repository.UserRepository;
import com.example.elearning.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds a default Admin account on application startup if one does not already exist.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;

    @Value("${ELMS_ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ELMS_ADMIN_PASSWORD:}")
    private String adminPassword;

    public DataInitializer(UserRepository userRepository, UserService userService) {
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.trim().isEmpty()
                || adminPassword == null || adminPassword.trim().isEmpty()) {
            return;
        }

        if (!userRepository.existsByEmail(adminEmail.trim())) {
            userService.createAdmin("System Admin", adminEmail, adminPassword);
        }
    }
}
