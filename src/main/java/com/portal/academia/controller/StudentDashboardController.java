
package com.portal.academia.controller;

import com.portal.academia.entity.StudentProfile;
import com.portal.academia.entity.User;

import com.portal.academia.repository.UserRepository;

import com.portal.academia.service.StudentProfileService;
import com.portal.academia.service.StudentSkillService;
import com.portal.academia.service.InternshipService;
import com.portal.academia.service.InternshipApplicationService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentDashboardController {

    private final StudentProfileService profileService;
    private final StudentSkillService skillService;
    private final InternshipService internshipService;
    private final InternshipApplicationService applicationService;
    private final UserRepository userRepository;

    public StudentDashboardController(
            StudentProfileService profileService,
            StudentSkillService skillService,
            InternshipService internshipService,
            InternshipApplicationService applicationService,
            UserRepository userRepository) {

        this.profileService = profileService;
        this.skillService = skillService;
        this.internshipService = internshipService;
        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/student/dashboard")
    public String showStudentDashboard(
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Get the logged-in user's ID and role from the session.
        Object sessionUserId = session.getAttribute("userId");
        Object sessionRole = session.getAttribute("userRole");

        // Check whether a user is logged in.
        if (!(sessionUserId instanceof Long)) {
            return "redirect:/login";
        }

        // Check the role without case sensitivity.
        if (!(sessionRole instanceof String)
                || !"STUDENT".equalsIgnoreCase(
                        ((String) sessionRole).trim())) {

            return "redirect:/login";
        }

        Long studentId = (Long) sessionUserId;

        // Verify that the student account exists.
        User student = userRepository.findById(studentId).orElse(null);

        if (student == null) {
            session.invalidate();
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Account not found. Please log in again."
            );
            return "redirect:/login";
        }

        // Verify that the student account is active.
        if (!Boolean.TRUE.equals(student.getActive())) {

            session.invalidate();

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Your account is deactivated. Please contact the administrator."
            );

            return "redirect:/login";
        }

        // Verify the database role as well.
        if (student.getRole() == null
                || !"STUDENT".equalsIgnoreCase(
                        student.getRole().trim())) {

            session.invalidate();
            return "redirect:/login";
        }

        // Student name
        model.addAttribute("studentName", student.getName());

        // Student profile
        StudentProfile profile = profileService.getProfile(studentId);

        model.addAttribute(
                "profileCount",
                profile == null ? 0 : 1
        );

        // Student skills
        int skillCount = skillService.getSkills(studentId).size();

        model.addAttribute("skillCount", skillCount);

        // Available internships
        int internshipCount =
                internshipService.getAllInternships().size();

        model.addAttribute("internshipCount", internshipCount);

        // Student applications
        int applicationCount =
                applicationService.getStudentApplications(studentId).size();

        model.addAttribute("applicationCount", applicationCount);

        // Profile completion
        boolean profileCompleted = profile != null
                && profile.getCollege() != null
                && !profile.getCollege().isBlank()
                && profile.getDepartment() != null
                && !profile.getDepartment().isBlank()
                && profile.getGraduationYear() != null
                && profile.getResumeFileName() != null
                && !profile.getResumeFileName().isBlank()
                && skillCount > 0;

        model.addAttribute("profileCompleted", profileCompleted);

        return "student-dashboard";
    }
}
