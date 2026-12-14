package com.portal.academia.controller;

import com.portal.academia.entity.StudentProfile;
import com.portal.academia.entity.User;

import com.portal.academia.repository.UserRepository;

import com.portal.academia.service.StudentProfileService;
import com.portal.academia.service.ResumeService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentProfileController {

    private final StudentProfileService profileService;
    private final ResumeService resumeService;
    private final UserRepository userRepository;

    public StudentProfileController(
            StudentProfileService profileService,
            ResumeService resumeService,
            UserRepository userRepository) {

        this.profileService = profileService;
        this.resumeService = resumeService;
        this.userRepository = userRepository;
    }

    // Verify student login, role and account status
    private Long validateStudent(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null) {
            return null;
        }

        if (!"STUDENT".equals(session.getAttribute("userRole"))) {
            return null;
        }

        User student = userRepository.findById(userId).orElse(null);

        if (student == null || !Boolean.TRUE.equals(student.getActive())) {

            session.invalidate();

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Your account is inactive or unavailable. Please contact the administrator."
            );

            return null;
        }

        return student.getId();
    }

    // Display student profile
    @GetMapping("/student/profile")
    public String showProfile(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long userId = validateStudent(session, redirectAttributes);

        if (userId == null) {
            return "redirect:/login";
        }

        StudentProfile profile = profileService.getProfile(userId);

        model.addAttribute("profile", profile);

        return "student-profile";
    }

    // Save student profile
    @PostMapping("/student/profile")
    public String saveProfile(
            @RequestParam String college,
            @RequestParam String department,
            @RequestParam Integer graduationYear,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = validateStudent(session, redirectAttributes);

        if (userId == null) {
            return "redirect:/login";
        }

        try {

            profileService.saveProfile(
                    userId,
                    college,
                    department,
                    graduationYear
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Student profile saved successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/student/profile";
    }

    // Upload student resume
    @PostMapping("/student/profile/resume")
    public String uploadResume(
            @RequestParam("resume") MultipartFile file,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = validateStudent(session, redirectAttributes);

        if (userId == null) {
            return "redirect:/login";
        }

        try {

            resumeService.uploadResume(userId, file);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Resume uploaded successfully!"
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/student/profile";
    }
}