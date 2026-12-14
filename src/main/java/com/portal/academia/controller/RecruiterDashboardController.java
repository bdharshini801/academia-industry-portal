
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecruiterDashboardController {

    private final UserRepository userRepository;

    public RecruiterDashboardController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/recruiter/dashboard")
    public String showRecruiterDashboard(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long recruiterId = (Long) session.getAttribute("userId");

        if (recruiterId == null ||
                !"RECRUITER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        // Check whether recruiter account is active
        User recruiter = userRepository.findById(recruiterId).orElse(null);

        if (recruiter == null || !Boolean.TRUE.equals(recruiter.getActive())) {

            session.invalidate();

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Your account has been deactivated by the Admin. Please contact the administrator."
            );

            return "redirect:/login";
        }

        String recruiterName =
                (String) session.getAttribute("userName");

        model.addAttribute("recruiterName", recruiterName);

        return "recruiter-dashboard";
    }
}
