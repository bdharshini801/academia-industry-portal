
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;
import com.portal.academia.service.InternshipApplicationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecruiterApplicationController {

    private final InternshipApplicationService applicationService;
    private final UserRepository userRepository;

    public RecruiterApplicationController(
            InternshipApplicationService applicationService,
            UserRepository userRepository) {

        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    // Validate recruiter session and account
    private Long validateRecruiter(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long recruiterId = (Long) session.getAttribute("userId");

        if (recruiterId == null ||
                !"RECRUITER".equals(session.getAttribute("userRole"))) {
            return null;
        }

        User recruiter = userRepository.findById(recruiterId)
                .orElse(null);

        if (recruiter == null ||
                !"RECRUITER".equals(recruiter.getRole()) ||
                !Boolean.TRUE.equals(recruiter.getActive())) {

            session.invalidate();

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Your account is inactive or unavailable. Please contact the administrator."
            );

            return null;
        }

        return recruiterId;
    }

    // Display applications received by recruiter
    @GetMapping("/recruiter/applications")
    public String showApplications(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long recruiterId = validateRecruiter(
                session, redirectAttributes);

        if (recruiterId == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "applications",
                applicationService.getRecruiterApplications(recruiterId)
        );

        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow();

        model.addAttribute(
                "recruiterName",
                recruiter.getName()
        );

        return "recruiter-applications";
    }

    // Accept or reject an application
    @PostMapping("/recruiter/applications/update")
    public String updateApplication(
            @RequestParam Long applicationId,
            @RequestParam String status,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long recruiterId = validateRecruiter(
                session, redirectAttributes);

        if (recruiterId == null) {
            return "redirect:/login";
        }

        try {
            applicationService.updateApplicationStatus(
                    applicationId,
                    recruiterId,
                    status
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Application status updated successfully!"
            );

        } catch (IllegalArgumentException |
                 IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/recruiter/applications";
    }
}
