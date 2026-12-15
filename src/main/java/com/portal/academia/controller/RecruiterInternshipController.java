
package com.portal.academia.controller;

import com.portal.academia.entity.Internship;
import com.portal.academia.service.InternshipService;

import jakarta.servlet.http.HttpSession;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class RecruiterInternshipController {

    private final InternshipService internshipService;

    public RecruiterInternshipController(
            InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    // Display internship management page
    @GetMapping("/recruiter/internships")
    public String showInternships(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long recruiterId = (Long) session.getAttribute("userId");

        if (recruiterId == null ||
                !"RECRUITER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        try {
            model.addAttribute(
                    "internships",
                    internshipService.getRecruiterInternships(recruiterId)
            );

            model.addAttribute(
                    "recruiterName",
                    session.getAttribute("userName")
            );

            return "recruiter-internships";

        } catch (IllegalStateException e) {
            session.invalidate();
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    // Add a new internship
    @PostMapping("/recruiter/internships/add")
    public String addInternship(
            @RequestParam String companyName,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String requiredSkills,
            @RequestParam String location,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate applicationDeadline,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long recruiterId = (Long) session.getAttribute("userId");

        if (recruiterId == null ||
                !"RECRUITER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        try {
            Internship internship = new Internship();

            internship.setCompanyName(companyName);
            internship.setTitle(title);
            internship.setDescription(description);
            internship.setRequiredSkills(requiredSkills);
            internship.setLocation(location);
            internship.setApplicationDeadline(applicationDeadline);

            internshipService.addInternship(recruiterId, internship);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Internship posted successfully!"
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/internships";
    }

    // Delete an internship
    @PostMapping("/recruiter/internships/delete")
    public String deleteInternship(
            @RequestParam Long internshipId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long recruiterId = (Long) session.getAttribute("userId");

        if (recruiterId == null ||
                !"RECRUITER".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        try {
            internshipService.deleteInternship(recruiterId, internshipId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Internship deleted successfully!"
            );

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/internships";
    }
}
