package com.example.elearning.controller;

import com.example.elearning.model.Admin;
import com.example.elearning.model.User;
import com.example.elearning.service.CourseService;
import com.example.elearning.service.EnrollmentService;
import com.example.elearning.service.AdminStatisticsService;
import com.example.elearning.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pages and simple management actions for administrators. */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AdminStatisticsService statisticsService;

    public AdminController(UserService userService,
                           CourseService courseService,
                           EnrollmentService enrollmentService,
                           AdminStatisticsService statisticsService) {
        this.userService = userService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.statisticsService = statisticsService;
    }

    private boolean isAdmin(HttpSession session) {
        return session.getAttribute("loggedInUser") instanceof Admin;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("admin", session.getAttribute("loggedInUser"));
        model.addAttribute("studentCount", userService.countStudents());
        model.addAttribute("instructorCount", userService.countInstructors());
        model.addAttribute("courseCount", courseService.countCourses());
        model.addAttribute("enrollmentCount", enrollmentService.countEnrollments());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("admin", session.getAttribute("loggedInUser"));
        model.addAttribute("students", userService.getAllStudents());
        model.addAttribute("instructors", userService.getAllInstructors());
        model.addAttribute("admins", userService.getAllAdmins());
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }

        User user = userService.findById(id);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "That user no longer exists.");
            return "redirect:/admin/users";
        }

        User loggedInAdmin = (User) session.getAttribute("loggedInUser");
        if (loggedInAdmin.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("error", "You cannot delete the administrator account you are using.");
            return "redirect:/admin/users";
        }

        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted.");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("error", "The user could not be deleted. No linked records were removed.");
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/courses")
    public String courses(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("admin", session.getAttribute("loggedInUser"));
        model.addAttribute("courses", courseService.getAllCourses());
        return "admin/courses";
    }

    @PostMapping("/courses/{id}/delete")
    public String deleteCourse(@PathVariable Long id,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        try {
            courseService.deleteCourse(id);
            redirectAttributes.addFlashAttribute("success", "Course deleted.");
        } catch (DataAccessException e) {
            redirectAttributes.addFlashAttribute("error",
                    "The course could not be deleted because the database rejected the request. No related records were removed.");
        }
        return "redirect:/admin/courses";
    }

    @GetMapping("/enrollments")
    public String enrollments(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("admin", session.getAttribute("loggedInUser"));
        model.addAttribute("enrollments", enrollmentService.getAllEnrollments());
        return "admin/enrollments";
    }

    @GetMapping("/reports")
    public String reports(HttpSession session, Model model) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        model.addAttribute("status", statisticsService.getStatus());
        model.addAttribute("report", statisticsService.getReport());
        model.addAttribute("running", statisticsService.isRunning());
        return "admin/reports";
    }

    @PostMapping("/reports/generate")
    public String generateReport(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            return "redirect:/login";
        }
        statisticsService.generateReport();
        redirectAttributes.addFlashAttribute("success", "Report generation started in the background.");
        return "redirect:/admin/reports";
    }
}
