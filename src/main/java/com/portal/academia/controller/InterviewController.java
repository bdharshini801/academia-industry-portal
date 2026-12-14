
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;
import com.portal.academia.service.InterviewService;

import jakarta.servlet.http.HttpSession;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/interviews")
public class InterviewController {

    private final InterviewService interviewService;
    private final UserRepository userRepository;

    public InterviewController(
            InterviewService interviewService,
            UserRepository userRepository) {

        this.interviewService = interviewService;
        this.userRepository = userRepository;
    }

    // Verify session and database account.
    private boolean isAuthorized(HttpSession session, String expectedRole) {

        Object userId = session.getAttribute("userId");
        Object userRole = session.getAttribute("userRole");

        if (!(userId instanceof Long) ||
                !expectedRole.equals(userRole)) {
            session.invalidate();
            return false;
        }

        User user = userRepository.findById((Long) userId)
                .orElse(null);

        if (user == null ||
                !expectedRole.equals(user.getRole()) ||
                !Boolean.TRUE.equals(user.getActive())) {

            session.invalidate();
            return false;
        }

        return true;
    }

    // 1. Recruiter interview dashboard
    @GetMapping("/recruiter")
    public String recruiterInterviews(
            Model model,
            HttpSession session) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        Long recruiterId = (Long) session.getAttribute("userId");

        model.addAttribute(
                "interviews",
                interviewService.getRecruiterInterviews(recruiterId));

        return "recruiter-interviews";
    }

    // 2. Student interview dashboard
    @GetMapping("/student")
    public String studentInterviews(
            Model model,
            HttpSession session) {

        if (!isAuthorized(session, "STUDENT")) {
            return "redirect:/login";
        }

        Long studentId = (Long) session.getAttribute("userId");

        model.addAttribute(
                "interviews",
                interviewService.getStudentInterviews(studentId));

        return "student-interviews";
    }

    // 3. Schedule an interview
    @PostMapping("/schedule")
    public String scheduleInterview(
            @RequestParam Long applicationId,
            @RequestParam Integer roundNumber,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime interviewDateTime,

            @RequestParam String interviewMode,
            @RequestParam(required = false) String meetingLink,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String instructions,

            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        Long recruiterId = (Long) session.getAttribute("userId");

        try {
            interviewService.scheduleInterview(
                    applicationId,
                    recruiterId,
                    roundNumber,
                    interviewDateTime,
                    interviewMode,
                    meetingLink,
                    location,
                    instructions);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Interview scheduled successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/recruiter/applications";
    }

    // 4. Reschedule an interview
    @PostMapping("/reschedule/{id}")
    public String rescheduleInterview(
            @PathVariable Long id,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime newDateTime,

            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        Long recruiterId = (Long) session.getAttribute("userId");

        try {
            interviewService.rescheduleInterview(
                    id, recruiterId, newDateTime);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Interview rescheduled successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/interviews/recruiter";
    }

    // 5. Cancel an interview
    @PostMapping("/cancel/{id}")
    public String cancelInterview(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        Long recruiterId = (Long) session.getAttribute("userId");

        try {
            interviewService.cancelInterview(id, recruiterId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Interview cancelled successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/interviews/recruiter";
    }

    // 6. Update interview result
    @PostMapping("/result/{id}")
    public String updateInterviewResult(
            @PathVariable Long id,
            @RequestParam String result,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        Long recruiterId = (Long) session.getAttribute("userId");

        try {
            interviewService.updateInterviewResult(
                    id, recruiterId, result);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Interview result updated successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage());
        }

        return "redirect:/interviews/recruiter";
    }
}
