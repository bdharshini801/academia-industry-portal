
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute User submittedUser,
            RedirectAttributes redirectAttributes) {

        try {

            if (submittedUser == null) {
                throw new IllegalArgumentException(
                        "Invalid registration details.");
            }

            // Create a fresh entity.
            // Never trust ID, active status, or other submitted fields.
            User user = new User();

            user.setName(submittedUser.getName());
            user.setEmail(submittedUser.getEmail());
            user.setPassword(submittedUser.getPassword());
            user.setPhone(submittedUser.getPhone());

            // Only allow student and recruiter registration.
            String role = submittedUser.getRole();

            if (role == null) {
                throw new IllegalArgumentException(
                        "Please select a valid account role.");
            }

            role = role.trim().toUpperCase();

            if (!"STUDENT".equals(role)
                    && !"RECRUITER".equals(role)) {

                throw new IllegalArgumentException(
                        "Only Student and Recruiter registration is allowed.");
            }

            user.setRole(role);

            // The service handles validation and password hashing.
            userService.registerUser(user);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Account created successfully!"
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/register";
        }
    }
}
