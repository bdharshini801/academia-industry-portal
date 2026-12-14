
package com.portal.academia.controller;

import com.portal.academia.service.ResumeAnalysisService;
import com.portal.academia.service.ResumeService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ResumeAnalysisController {

    private final ResumeService resumeService;

    public ResumeAnalysisController(ResumeService resumeService) {
        this.resumeService = resumeService;
    }

    // Display resume analysis page
    @GetMapping("/student/resume-analysis")
    public String showResumeAnalysis(
            HttpSession session,
            Model model) {

        if (session.getAttribute("userId") == null ||
                !"STUDENT".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        model.addAttribute("studentName",
                session.getAttribute("userName"));

        return "resume-analysis";
    }

    // Analyze complete uploaded resume
    @PostMapping("/student/analyze-resume")
    public String analyzeResume(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (session.getAttribute("userId") == null ||
                !"STUDENT".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        Long userId = (Long) session.getAttribute("userId");

        try {

            ResumeAnalysisService.ResumeData resumeData =
                    resumeService.analyzeCompleteResume(userId);

            model.addAttribute("studentName",
                    session.getAttribute("userName"));

            model.addAttribute("resumeData", resumeData);

            model.addAttribute("detectedSkills",
                    resumeData.getSkills());

            model.addAttribute("skillCount",
                    resumeData.getSkills().size());

            model.addAttribute("successMessage",
                    "Your resume has been analyzed successfully!");

            return "resume-analysis";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());

            return "redirect:/student/resume-analysis";
        }
    }
}
