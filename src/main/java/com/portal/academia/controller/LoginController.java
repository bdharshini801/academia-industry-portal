package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class LoginController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public LoginController(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @PostMapping("/login")
    public String loginUser(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String password,
            @RequestParam(required = false) String role,
            HttpServletRequest request,
            Model model) {

        // Remove any previous session before processing login.
        HttpSession oldSession = request.getSession(false);

        if (oldSession != null) {
            oldSession.invalidate();
        }

        // Validate submitted fields.
        if (email == null || email.isBlank()
                || password == null || password.isBlank()
                || role == null || role.isBlank()) {

            model.addAttribute(
                    "error",
                    "Please enter your email, password and account role."
            );

            return "login";
        }

        String normalizedEmail = email.trim().toLowerCase();
        String selectedRole = role.trim().toUpperCase();

        if (!"STUDENT".equals(selectedRole)
                && !"RECRUITER".equals(selectedRole)
                && !"ADMIN".equals(selectedRole)) {

            model.addAttribute("error", "Invalid login details.");
            return "login";
        }

        // Find account using normalized email.
        Optional<User> optionalUser =
                userRepository.findByEmail(normalizedEmail);

        if (optionalUser.isEmpty()) {
            model.addAttribute(
                    "error",
                    "Invalid email or password."
            );
            return "login";
        }

        User user = optionalUser.get();

        // Check account activation.
        if (!Boolean.TRUE.equals(user.getActive())) {
            model.addAttribute(
                    "error",
                    "Your account is inactive. Please contact the administrator."
            );
            return "login";
        }

        // Verify stored BCrypt password.
        if (user.getPassword() == null
                || !passwordEncoder.matches(
                        password, user.getPassword())) {

            model.addAttribute(
                    "error",
                    "Invalid email or password."
            );
            return "login";
        }

        // Verify selected role against database role.
        if (user.getRole() == null
                || !user.getRole().equalsIgnoreCase(selectedRole)) {

            model.addAttribute(
                    "error",
                    "Selected role does not match your account."
            );
            return "login";
        }

        // Create a fresh session after successful authentication.
        HttpSession newSession = request.getSession(true);

        // Rotate session ID to prevent session fixation.
        request.changeSessionId();

        // Store only database-verified account details.
        newSession.setAttribute("userId", user.getId());
        newSession.setAttribute("userName", user.getName());
        newSession.setAttribute("userRole", user.getRole());

        // Redirect according to database role.
        if ("STUDENT".equalsIgnoreCase(user.getRole())) {
            return "redirect:/student/dashboard";
        }

        if ("RECRUITER".equalsIgnoreCase(user.getRole())) {
            return "redirect:/recruiter/dashboard";
        }

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return "redirect:/admin/dashboard";
        }

        // Reject unexpected database roles.
        newSession.invalidate();

        model.addAttribute("error", "Invalid login details.");
        return "login";
    }
}
