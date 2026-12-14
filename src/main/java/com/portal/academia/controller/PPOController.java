
package com.portal.academia.controller;

import com.portal.academia.entity.*;
import com.portal.academia.repository.*;
import com.portal.academia.service.PPOService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Controller
@RequestMapping("/ppo")
public class PPOController {

    private final PPOService ppoService;
    private final InternshipApplicationRepository applicationRepository;
    private final PPORecordRepository ppoRecordRepository;
    private final UserRepository userRepository;
    private final InternshipPerformanceTrackingRepository performanceRepository;

    public PPOController(
            PPOService ppoService,
            InternshipApplicationRepository applicationRepository,
            PPORecordRepository ppoRecordRepository,
            UserRepository userRepository,
            InternshipPerformanceTrackingRepository performanceRepository) {

        this.ppoService = ppoService;
        this.applicationRepository = applicationRepository;
        this.ppoRecordRepository = ppoRecordRepository;
        this.userRepository = userRepository;
        this.performanceRepository = performanceRepository;
    }

    // Verify session and current database account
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

    // Recruiter submits mentor evaluation
    @PostMapping("/mentor-evaluation/{applicationId}")
    public String saveMentorEvaluation(
            @PathVariable Long applicationId,
            @RequestParam String mentorName,
            @RequestParam Integer technical,
            @RequestParam Integer communication,
            @RequestParam Integer teamwork,
            @RequestParam Integer problemSolving,
            @RequestParam Integer punctuality,
            @RequestParam(required = false) String feedback,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        try {
            Long recruiterId = (Long) session.getAttribute("userId");

            InternshipApplication application =
                    getRecruiterApplication(applicationId, session);

            ppoService.saveMentorEvaluation(
                    recruiterId,
                    application,
                    mentorName,
                    technical,
                    communication,
                    teamwork,
                    problemSolving,
                    punctuality,
                    feedback
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Mentor evaluation saved successfully!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/applications";
    }

    // Recruiter creates PPO offer
    @PostMapping("/create/{applicationId}")
    public String createPPO(
            @PathVariable Long applicationId,
            @RequestParam String jobRole,
            @RequestParam(required = false) String employmentType,
            @RequestParam(required = false) Double annualPackage,
            @RequestParam(required = false) LocalDate offerDate,
            @RequestParam(required = false) LocalDate joiningDate,
            @RequestParam(required = false) String recruiterRemarks,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        try {
            Long recruiterId = (Long) session.getAttribute("userId");

            InternshipApplication application =
                    getRecruiterApplication(applicationId, session);

            if (!"ACCEPTED".equals(application.getStatus())) {
                throw new IllegalArgumentException(
                        "Only accepted internship applications are eligible for PPO."
                );
            }

            ppoService.createPPORecord(
                    recruiterId,
                    application,
                    jobRole,
                    employmentType,
                    annualPackage,
                    offerDate,
                    joiningDate,
                    recruiterRemarks
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "PPO offer created successfully!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/applications";
    }

    // Save internship performance
    @PostMapping("/performance/{applicationId}")
    public String savePerformance(
            @PathVariable Long applicationId,
            @RequestParam Double attendancePercentage,
            @RequestParam Integer totalTasks,
            @RequestParam Integer completedTasks,
            @RequestParam(required = false) String performanceRemarks,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        try {
            Long recruiterId = (Long) session.getAttribute("userId");

            InternshipApplication application =
                    getRecruiterApplication(applicationId, session);

            if (!"ACCEPTED".equals(application.getStatus())) {
                throw new IllegalArgumentException(
                        "Performance can only be recorded for accepted applications."
                );
            }

            ppoService.savePerformance(
                    recruiterId,
                    application,
                    attendancePercentage,
                    totalTasks,
                    completedTasks,
                    performanceRemarks
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Internship performance saved successfully!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/recruiter/applications";
    }

    // Student accepts or declines PPO
    @PostMapping("/respond/{ppoId}")
    public String respondToPPO(
            @PathVariable Long ppoId,
            @RequestParam String decision,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "STUDENT")) {
            return "redirect:/login";
        }

        try {
            Long studentId = (Long) session.getAttribute("userId");

            ppoService.respondToPPO(
                    studentId,
                    ppoId,
                    decision
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your PPO decision has been submitted!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/ppo/student";
    }

    // Recruiter confirms student joining
    @PostMapping("/mark-joined/{ppoId}")
    public String markAsJoined(
            @PathVariable Long ppoId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        try {
            Long recruiterId = (Long) session.getAttribute("userId");

            ppoService.markAsJoined(
                    recruiterId,
                    ppoId
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Student joining status updated!"
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/ppo/recruiter";
    }

    // Student PPO dashboard
    @GetMapping("/student")
    public String studentPPO(
            HttpSession session,
            Model model) {

        if (!isAuthorized(session, "STUDENT")) {
            return "redirect:/login";
        }

        Long studentId = (Long) session.getAttribute("userId");

        User student = userRepository.findById(studentId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Student not found."));

        List<PPORecord> ppoRecords =
                ppoRecordRepository.findByApplication_Student(student);

        model.addAttribute("ppoRecords", ppoRecords);

        model.addAttribute(
                "performanceByApplicationId",
                getPerformanceMap(ppoRecords)
        );

        return "student-ppo";
    }

    // Recruiter PPO dashboard
    @GetMapping("/recruiter")
    public String recruiterPPO(
            HttpSession session,
            Model model) {

        if (!isAuthorized(session, "RECRUITER")) {
            return "redirect:/login";
        }

        Long recruiterId = (Long) session.getAttribute("userId");

        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Recruiter not found."));

        List<PPORecord> ppoRecords =
                ppoRecordRepository.findByApplication_Internship_Recruiter(recruiter);

        model.addAttribute("ppoRecords", ppoRecords);

        model.addAttribute(
                "performanceByApplicationId",
                getPerformanceMap(ppoRecords)
        );

        return "recruiter-ppo";
    }

    // Build performance map using application ID
    private Map<Long, InternshipPerformance> getPerformanceMap(
            List<PPORecord> ppoRecords) {

        Map<Long, InternshipPerformance> performanceMap = new HashMap<>();

        for (PPORecord record : ppoRecords) {

            if (record.getApplication() == null) {
                continue;
            }

            Long applicationId = record.getApplication().getId();

            performanceRepository
                    .findByApplication(record.getApplication())
                    .ifPresent(performance ->
                            performanceMap.put(applicationId, performance)
                    );
        }

        return performanceMap;
    }

    // Verify recruiter owns the internship application
    private InternshipApplication getRecruiterApplication(
            Long applicationId,
            HttpSession session) {

        Long recruiterId = (Long) session.getAttribute("userId");

        if (applicationId == null) {
            throw new IllegalArgumentException("Invalid application ID.");
        }

        InternshipApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Application not found."));

        if (application.getInternship() == null ||
                application.getInternship().getRecruiter() == null ||
                !Objects.equals(
                        application.getInternship().getRecruiter().getId(),
                        recruiterId)) {

            throw new SecurityException(
                    "You cannot access this application."
            );
        }

        return application;
    }
}
