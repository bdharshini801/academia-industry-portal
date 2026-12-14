
package com.portal.academia.controller;

import com.portal.academia.service.AdminReportService;
import com.portal.academia.service.AdminPdfReportService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final AdminReportService reportService;
    private final AdminPdfReportService pdfReportService;

    private static final String EXCEL_CONTENT_TYPE =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    public AdminReportController(
            AdminReportService reportService,
            AdminPdfReportService pdfReportService) {

        this.reportService = reportService;
        this.pdfReportService = pdfReportService;
    }

    // Check whether the logged-in user is an admin
    private boolean isAdmin(HttpSession session) {

        Object userId = session.getAttribute("userId");
        Object userRole = session.getAttribute("userRole");

        return userId != null
                && "ADMIN".equals(userRole);
    }

    // Common Excel download response
    private ResponseEntity<byte[]> downloadExcel(
            byte[] fileData,
            String fileName) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(
                MediaType.parseMediaType(EXCEL_CONTENT_TYPE)
        );

        headers.set(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + fileName + "\""
        );

        headers.setContentLength(fileData.length);

        return new ResponseEntity<>(
                fileData,
                headers,
                HttpStatus.OK
        );
    }

    // Common PDF download response
    private ResponseEntity<byte[]> downloadPdf(
            byte[] fileData,
            String fileName) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_PDF);

        headers.set(
                HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=\"" + fileName + "\""
        );

        headers.setContentLength(fileData.length);

        return new ResponseEntity<>(
                fileData,
                headers,
                HttpStatus.OK
        );
    }

    // ==========================================
    // EXCEL EXPORTS
    // ==========================================

    @GetMapping("/students/export")
    public ResponseEntity<byte[]> exportStudents(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadExcel(
                reportService.exportStudents(),
                "Students_Report.xlsx"
        );
    }

    @GetMapping("/recruiters/export")
    public ResponseEntity<byte[]> exportRecruiters(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadExcel(
                reportService.exportRecruiters(),
                "Recruiters_Report.xlsx"
        );
    }

    @GetMapping("/internships/export")
    public ResponseEntity<byte[]> exportInternships(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadExcel(
                reportService.exportInternships(),
                "Internships_Report.xlsx"
        );
    }

    @GetMapping("/applications/export")
    public ResponseEntity<byte[]> exportApplications(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadExcel(
                reportService.exportApplications(),
                "Applications_Report.xlsx"
        );
    }

    // ==========================================
    // PDF EXPORTS
    // ==========================================

    @GetMapping("/students/export/pdf")
    public ResponseEntity<byte[]> exportStudentsPdf(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadPdf(
                pdfReportService.exportStudents(),
                "Students_Report.pdf"
        );
    }

    @GetMapping("/recruiters/export/pdf")
    public ResponseEntity<byte[]> exportRecruitersPdf(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadPdf(
                pdfReportService.exportRecruiters(),
                "Recruiters_Report.pdf"
        );
    }

    @GetMapping("/internships/export/pdf")
    public ResponseEntity<byte[]> exportInternshipsPdf(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadPdf(
                pdfReportService.exportInternships(),
                "Internships_Report.pdf"
        );
    }

    @GetMapping("/applications/export/pdf")
    public ResponseEntity<byte[]> exportApplicationsPdf(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return downloadPdf(
                pdfReportService.exportApplications(),
                "Applications_Report.pdf"
        );
    }
}
