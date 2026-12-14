
package com.portal.academia.controller;

import com.portal.academia.entity.StudentSkill;
import com.portal.academia.entity.User;

import com.portal.academia.repository.UserRepository;
import com.portal.academia.service.StudentSkillService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class StudentSkillController {

    private final StudentSkillService skillService;
    private final UserRepository userRepository;

    public StudentSkillController(
            StudentSkillService skillService,
            UserRepository userRepository) {

        this.skillService = skillService;
        this.userRepository = userRepository;
    }

    // Validate student session and account status
    private Long validateStudent(
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = (Long) session.getAttribute("userId");

        if (userId == null ||
                !"STUDENT".equals(session.getAttribute("userRole"))) {

            return null;
        }

        User student = userRepository.findById(userId)
                .orElse(null);

        if (student == null ||
                !Boolean.TRUE.equals(student.getActive()) ||
                !"STUDENT".equals(student.getRole())) {

            session.invalidate();

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Your account is inactive or unavailable. Please contact the administrator."
            );

            return null;
        }

        return userId;
    }

    // Display student skills
    @GetMapping("/student/skills")
    public String showSkills(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        Long userId = validateStudent(
                session, redirectAttributes);

        if (userId == null) {
            return "redirect:/login";
        }

        List<StudentSkill> skills =
                skillService.getSkills(userId);

        model.addAttribute("skills", skills);

        return "student-skills";
    }

    // Add a new skill
    @PostMapping("/student/skills/add")
    public String addSkill(
            @RequestParam String skillName,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = validateStudent(
                session, redirectAttributes);

        if (userId == null) {
            return "redirect:/login";
        }

        try {
            skillService.addSkill(userId, skillName);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Skill added successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/student/skills";
    }

    // Delete a student skill
    @PostMapping("/student/skills/delete")
    public String deleteSkill(
            @RequestParam Long skillId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = validateStudent(
                session, redirectAttributes);

        if (userId == null) {
            return "redirect:/login";
        }

        try {
            skillService.deleteSkill(userId, skillId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Skill deleted successfully!");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/student/skills";
    }
}
