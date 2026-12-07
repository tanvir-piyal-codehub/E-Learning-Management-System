package com.example.elearning.controller;

import com.example.elearning.exception.InvalidLoginException;
import com.example.elearning.exception.InvalidSubmissionException;
import com.example.elearning.model.User;
import com.example.elearning.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Handles user registration, login, and logout using simple HTTP sessions.
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser != null) {
            // Runtime polymorphism: calls Student, Instructor, or Admin's getDashboardType()
            return "redirect:" + loggedInUser.getDashboardType();
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        try {
            User user = userService.login(email, password);
            session.setAttribute("loggedInUser", user);
            // Runtime polymorphism: redirects to /student/dashboard, /instructor/dashboard, or /admin/dashboard
            return "redirect:" + user.getDashboardType();
        } catch (InvalidLoginException e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam String role,
                           Model model) {
        try {
            userService.registerUser(name, email, password, role);
            model.addAttribute("success", "Registration successful! Please log in.");
            return "login";
        } catch (InvalidSubmissionException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout=true";
    }
}
