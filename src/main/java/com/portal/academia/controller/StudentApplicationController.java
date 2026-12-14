
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;
import com.portal.academia.service.InternshipApplicationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentApplicationController {

    private final InternshipApplicationService applicationService;
    private final UserRepository userRepository;

    public StudentApplicationController(
            InternshipApplicationService applicationService,
            UserRepository userRepository) {

        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/student/applications")
    public String showApplications(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long studentId = (Long) session.getAttribute("userId");

        if (studentId == null ||
                !"STUDENT".equals(session.getAttribute("userRole"))) {

            return "redirect:/login";
        }

        User student = userRepository.findById(studentId)
                .orElse(null);

        if (student == null ||
                !"STUDENT".equals(student.getRole()) ||
                !Boolean.TRUE.equals(student.getActive())) {

            session.invalidate();

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Your account is inactive or unavailable. Please contact the administrator."
            );

            return "redirect:/login";
        }

        model.addAttribute(
                "applications",
                applicationService.getStudentApplications(studentId)
        );

        return "student-applications";
    }
}
