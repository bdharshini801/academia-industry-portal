package com.portal.academia.controller;

import com.portal.academia.entity.Internship;
import com.portal.academia.entity.InternshipApplication;
import com.portal.academia.entity.StudentSkill;

import com.portal.academia.service.InternshipService;
import com.portal.academia.service.InternshipApplicationService;
import com.portal.academia.service.StudentSkillService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
public class StudentInternshipController {

    private final InternshipService internshipService;
    private final InternshipApplicationService applicationService;
    private final StudentSkillService skillService;

    public StudentInternshipController(
            InternshipService internshipService,
            InternshipApplicationService applicationService,
            StudentSkillService skillService) {

        this.internshipService = internshipService;
        this.applicationService = applicationService;
        this.skillService = skillService;
    }

    @GetMapping("/student/internships")
    public String showInternships(HttpSession session, Model model) {

        Long studentId = (Long) session.getAttribute("userId");

        if (studentId == null ||
                !"STUDENT".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        // Get all internships
        List<Internship> internships =
                internshipService.getAllInternships();

        // Get student's saved skills
        List<StudentSkill> studentSkills =
                skillService.getSkills(studentId);

        Set<String> studentSkillNames = new HashSet<>();

        for (StudentSkill skill : studentSkills) {
            studentSkillNames.add(
                    skill.getSkillName().trim().toLowerCase(Locale.ROOT)
            );
        }

        // Store skill matching information
        Map<Long, Integer> matchPercentages = new HashMap<>();
        Map<Long, String> matchedSkillsText = new HashMap<>();
        Map<Long, String> missingSkillsText = new HashMap<>();

        for (Internship internship : internships) {

            String requiredSkillsValue = internship.getRequiredSkills();

            List<String> requiredSkills = new ArrayList<>();

            if (requiredSkillsValue != null &&
                    !requiredSkillsValue.isBlank()) {

                requiredSkills = Arrays.stream(
                                requiredSkillsValue.split(","))
                        .map(String::trim)
                        .filter(skill -> !skill.isEmpty())
                        .toList();
            }

            List<String> matchedSkills = new ArrayList<>();
            List<String> missingSkills = new ArrayList<>();

            for (String requiredSkill : requiredSkills) {

                if (studentSkillNames.contains(
                        requiredSkill.toLowerCase(Locale.ROOT))) {

                    matchedSkills.add(requiredSkill);

                } else {
                    missingSkills.add(requiredSkill);
                }
            }

            // Calculate match percentage
            int percentage = requiredSkills.isEmpty()
                    ? 0
                    : (int) Math.round(
                            matchedSkills.size() * 100.0
                                    / requiredSkills.size());

            matchPercentages.put(internship.getId(), percentage);

            matchedSkillsText.put(
                    internship.getId(),
                    matchedSkills.isEmpty()
                            ? "No matching skills yet"
                            : String.join(", ", matchedSkills)
            );

            missingSkillsText.put(
                    internship.getId(),
                    requiredSkills.isEmpty()
                            ? "Required skills not specified"
                            : missingSkills.isEmpty()
                                    ? "You have all the required skills!"
                                    : String.join(", ", missingSkills)
            );
        }

        // Show best-matched internships first
        internships.sort((first, second) ->
                Integer.compare(
                        matchPercentages.get(second.getId()),
                        matchPercentages.get(first.getId())
                )
        );

        model.addAttribute("internships", internships);
        model.addAttribute("matchPercentages", matchPercentages);
        model.addAttribute("matchedSkillsText", matchedSkillsText);
        model.addAttribute("missingSkillsText", missingSkillsText);

        // Get student's application statuses
        List<InternshipApplication> applications =
                applicationService.getStudentApplications(studentId);

        Map<Long, String> applicationStatuses = new HashMap<>();

        for (InternshipApplication app : applications) {
            applicationStatuses.put(
                    app.getInternship().getId(),
                    app.getStatus()
            );
        }

        model.addAttribute("applicationStatuses", applicationStatuses);

        return "student-internships";
    }

    @PostMapping("/student/internships/apply")
    public String applyForInternship(
            @RequestParam Long internshipId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long studentId = (Long) session.getAttribute("userId");

        if (studentId == null ||
                !"STUDENT".equals(session.getAttribute("userRole"))) {
            return "redirect:/login";
        }

        try {
            applicationService.applyForInternship(
                    studentId, internshipId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Application submitted successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/student/internships";
    }
}
