
package com.portal.academia.controller;

import com.portal.academia.entity.User;
import com.portal.academia.entity.InternshipApplication;

import com.portal.academia.repository.UserRepository;
import com.portal.academia.repository.StudentProfileRepository;
import com.portal.academia.repository.StudentSkillRepository;
import com.portal.academia.repository.InternshipRepository;
import com.portal.academia.repository.InternshipApplicationRepository;

import com.portal.academia.service.AdminExcelExportService;
import com.portal.academia.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.data.domain.Sort;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipApplicationRepository applicationRepository;
    private final AdminExcelExportService excelExportService;
    private final UserService userService;

    public AdminController(
            UserRepository userRepository,
            StudentProfileRepository studentProfileRepository,
            StudentSkillRepository studentSkillRepository,
            InternshipRepository internshipRepository,
            InternshipApplicationRepository applicationRepository,
            AdminExcelExportService excelExportService,
            UserService userService) {

        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.internshipRepository = internshipRepository;
        this.applicationRepository = applicationRepository;
        this.excelExportService = excelExportService;
        this.userService = userService;
    }

    // ==========================================
    // ADMIN DASHBOARD
    // ==========================================

    @GetMapping("/admin/dashboard")
    public String showAdminDashboard(
            HttpSession session,
            Model model) {

        User admin = getAuthorizedAdmin(session);

        if (admin == null) {
            return "redirect:/login";
        }

        model.addAttribute("adminName", admin.getName());

        List<User> allUsers = userRepository.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        );

        List<User> students = allUsers.stream()
                .filter(user -> "STUDENT".equals(user.getRole()))
                .collect(Collectors.toList());

        List<User> recruiters = allUsers.stream()
                .filter(user -> "RECRUITER".equals(user.getRole()))
                .collect(Collectors.toList());

        model.addAttribute("allUsers", allUsers);
        model.addAttribute("students", students);
        model.addAttribute("recruiters", recruiters);

        // USER STATISTICS

        model.addAttribute("totalUsers", allUsers.size());
        model.addAttribute("totalStudents", students.size());
        model.addAttribute("totalRecruiters", recruiters.size());

        long activeUsers = allUsers.stream()
                .filter(user -> Boolean.TRUE.equals(user.getActive()))
                .count();

        long inactiveUsers = allUsers.stream()
                .filter(user -> !Boolean.TRUE.equals(user.getActive()))
                .count();

        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("inactiveUsers", inactiveUsers);

        // INTERNSHIP LIST AND STATISTICS

        var allInternships =
                internshipRepository.findAllByOrderByIdDesc();

        model.addAttribute("allInternships", allInternships);
        model.addAttribute("totalInternships", allInternships.size());

        // APPLICATION LIST AND STATISTICS

        List<InternshipApplication> allApplications =
                applicationRepository.findAllWithDetails();

        model.addAttribute("allApplications", allApplications);
        model.addAttribute("totalApplications", allApplications.size());

        long pendingApplications = allApplications.stream()
                .filter(application ->
                        "PENDING".equalsIgnoreCase(application.getStatus()))
                .count();

        long acceptedApplications = allApplications.stream()
                .filter(application ->
                        "ACCEPTED".equalsIgnoreCase(application.getStatus()))
                .count();

        long rejectedApplications = allApplications.stream()
                .filter(application ->
                        "REJECTED".equalsIgnoreCase(application.getStatus()))
                .count();

        model.addAttribute("pendingApplications", pendingApplications);
        model.addAttribute("acceptedApplications", acceptedApplications);
        model.addAttribute("rejectedApplications", rejectedApplications);

        return "admin-dashboard";
    }

    // ==========================================
    // ACTIVATE / DEACTIVATE USER
    // ==========================================

    @PostMapping("/admin/toggle-user/{id}")
    public String toggleUserStatus(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User admin = getAuthorizedAdmin(session);

        if (admin == null) {
            return "redirect:/login";
        }

        if (admin.getId().equals(id)) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "You cannot deactivate your own admin account!"
            );
            return "redirect:/admin/dashboard";
        }

        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "User not found!"
            );
            return "redirect:/admin/dashboard";
        }

        if ("ADMIN".equals(user.getRole())) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Admin accounts cannot be deactivated!"
            );
            return "redirect:/admin/dashboard";
        }

        if (!"STUDENT".equals(user.getRole())
                && !"RECRUITER".equals(user.getRole())) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Invalid user role!"
            );
            return "redirect:/admin/dashboard";
        }

        boolean currentStatus = Boolean.TRUE.equals(user.getActive());

        user.setActive(!currentStatus);
        userRepository.save(user);

        if (Boolean.TRUE.equals(user.getActive())) {
            redirectAttributes.addFlashAttribute(
                    "success",
                    user.getName() + "'s account has been activated!"
            );
        } else {
            redirectAttributes.addFlashAttribute(
                    "success",
                    user.getName() + "'s account has been deactivated!"
            );
        }

        return "redirect:/admin/dashboard";
    }

    // ==========================================
    // RESET RECRUITER PASSWORD - ADMIN ONLY
    // ==========================================

    @PostMapping("/admin/reset-recruiter-password/{id}")
    public String resetRecruiterPassword(
            @PathVariable Long id,
            @RequestParam String newPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User admin = getAuthorizedAdmin(session);

        if (admin == null) {
            return "redirect:/login";
        }

        try {
            userService.resetRecruiterPassword(id, newPassword);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Recruiter password has been reset successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/admin/dashboard";
    }

    // ==========================================
    // STUDENT DETAILS
    // ==========================================

    @GetMapping("/admin/student/{id}")
    public String showStudentDetails(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (getAuthorizedAdmin(session) == null) {
            return "redirect:/login";
        }

        User student = userRepository.findById(id).orElse(null);

        if (student == null || !"STUDENT".equals(student.getRole())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("student", student);

        model.addAttribute(
                "studentProfile",
                studentProfileRepository.findByUser(student).orElse(null)
        );

        model.addAttribute(
                "skills",
                studentSkillRepository.findByUser(student)
        );

        model.addAttribute(
                "applications",
                applicationRepository.findByStudent(student)
        );

        return "admin-student-details";
    }

    // ==========================================
    // RECRUITER DETAILS
    // ==========================================

    @GetMapping("/admin/recruiter/{id}")
    public String showRecruiterDetails(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        if (getAuthorizedAdmin(session) == null) {
            return "redirect:/login";
        }

        User recruiter = userRepository.findById(id).orElse(null);

        if (recruiter == null || !"RECRUITER".equals(recruiter.getRole())) {
            return "redirect:/admin/dashboard";
        }

        model.addAttribute("recruiter", recruiter);

        model.addAttribute(
                "internships",
                internshipRepository.findByRecruiter(recruiter)
        );

        model.addAttribute(
                "applications",
                applicationRepository.findByInternship_Recruiter(recruiter)
        );

        return "admin-recruiter-details";
    }

    // ==========================================
    // EXCEL RESPONSE HELPER
    // ==========================================

    private ResponseEntity<byte[]> createExcelResponse(
            byte[] data,
            String fileName) {

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\""
                )
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                ))
                .contentLength(data.length)
                .body(data);
    }

    // ==========================================
    // EXPORT STUDENTS
    // ==========================================

    @GetMapping("/admin/export/students")
    public ResponseEntity<byte[]> exportStudents(
            HttpSession session) throws IOException {

        if (getAuthorizedAdmin(session) == null) {
            return ResponseEntity.status(403).build();
        }

        return createExcelResponse(
                excelExportService.exportStudents(),
                "Students_Report.xlsx"
        );
    }

    // ==========================================
    // EXPORT RECRUITERS
    // ==========================================

    @GetMapping("/admin/export/recruiters")
    public ResponseEntity<byte[]> exportRecruiters(
            HttpSession session) throws IOException {

        if (getAuthorizedAdmin(session) == null) {
            return ResponseEntity.status(403).build();
        }

        return createExcelResponse(
                excelExportService.exportRecruiters(),
                "Recruiters_Report.xlsx"
        );
    }

    // ==========================================
    // EXPORT INTERNSHIPS
    // ==========================================

    @GetMapping("/admin/export/internships")
    public ResponseEntity<byte[]> exportInternships(
            HttpSession session) throws IOException {

        if (getAuthorizedAdmin(session) == null) {
            return ResponseEntity.status(403).build();
        }

        return createExcelResponse(
                excelExportService.exportInternships(),
                "Internships_Report.xlsx"
        );
    }

    // ==========================================
    // EXPORT APPLICATIONS
    // ==========================================

    @GetMapping("/admin/export/applications")
    public ResponseEntity<byte[]> exportApplications(
            HttpSession session) throws IOException {

        if (getAuthorizedAdmin(session) == null) {
            return ResponseEntity.status(403).build();
        }

        return createExcelResponse(
                excelExportService.exportApplications(),
                "Applications_Report.xlsx"
        );
    }

    // ==========================================
    // ADMIN SESSION VALIDATION
    // ==========================================

    private User getAuthorizedAdmin(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object userRole = session.getAttribute("userRole");

        if (userId == null || !"ADMIN".equals(String.valueOf(userRole))) {
            return null;
        }

        Long adminId;

        try {
            if (userId instanceof Number) {
                adminId = ((Number) userId).longValue();
            } else {
                adminId = Long.parseLong(userId.toString());
            }
        } catch (NumberFormatException e) {
            return null;
        }

        User admin = userRepository.findById(adminId).orElse(null);

        if (admin == null
                || !"ADMIN".equals(admin.getRole())
                || !Boolean.TRUE.equals(admin.getActive())) {
            return null;
        }

        return admin;
    }
}
