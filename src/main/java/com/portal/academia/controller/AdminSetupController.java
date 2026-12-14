
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;
import com.portal.academia.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminSetupController {

    private final UserService userService;
    private final UserRepository userRepository;

    public AdminSetupController(
            UserService userService,
            UserRepository userRepository) {

        this.userService = userService;
        this.userRepository = userRepository;
    }

    // Display the first-admin setup page only if no admin exists.
    @GetMapping("/admin/setup")
    public String showAdminSetup() {

        if (userRepository.countByRole("ADMIN") > 0) {
            return "redirect:/login";
        }

        return "admin-setup";
    }

    // Create the first administrator.
    @PostMapping("/admin/setup")
    public synchronized String createFirstAdmin(
            @ModelAttribute("user") User formUser,
            RedirectAttributes redirectAttributes,
            Model model) {

        // Prevent another admin from being created after setup.
        if (userRepository.countByRole("ADMIN") > 0) {
            return "redirect:/login";
        }

        try {
            // Create a fresh User object instead of saving
            // all fields submitted by the browser.
            User admin = new User();

            admin.setName(formUser.getName());
            admin.setEmail(formUser.getEmail());
            admin.setPassword(formUser.getPassword());
            admin.setPhone(formUser.getPhone());

            // The role is always ADMIN.
            admin.setRole("ADMIN");

            // Create the admin using the existing service.
            userService.createAdmin(admin);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Admin account created successfully! Please login."
            );

            return "redirect:/login";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", formUser);

            return "admin-setup";
        }
    }
}
