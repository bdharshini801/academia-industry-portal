
package com.portal.academia.service;

import com.portal.academia.entity.User;
import com.portal.academia.entity.StudentProfile;
import com.portal.academia.entity.StudentSkill;
import com.portal.academia.entity.Internship;
import com.portal.academia.entity.InternshipApplication;

import com.portal.academia.repository.UserRepository;
import com.portal.academia.repository.StudentProfileRepository;
import com.portal.academia.repository.StudentSkillRepository;
import com.portal.academia.repository.InternshipRepository;
import com.portal.academia.repository.InternshipApplicationRepository;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminExcelExportService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipApplicationRepository applicationRepository;

    public AdminExcelExportService(
            UserRepository userRepository,
            StudentProfileRepository studentProfileRepository,
            StudentSkillRepository studentSkillRepository,
            InternshipRepository internshipRepository,
            InternshipApplicationRepository applicationRepository) {

        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.studentSkillRepository = studentSkillRepository;
        this.internshipRepository = internshipRepository;
        this.applicationRepository = applicationRepository;
    }

    // ==========================================
    // COMMON EXCEL FORMATTING
    // ==========================================

    private CellStyle createHeaderStyle(Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());

        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true);

        return style;
    }

    // FIXED: Vertical alignment is configured through CellStyle.
    private void setCell(Row row, int column, String value) {

        Cell cell = row.createCell(column);
        cell.setCellValue(value == null ? "" : value);

        CellStyle style = cell.getSheet()
                .getWorkbook()
                .createCellStyle();

        style.setVerticalAlignment(VerticalAlignment.CENTER);
        cell.setCellStyle(style);
    }

    private void formatSheet(
            Sheet sheet,
            Row header,
            CellStyle headerStyle,
            int columnCount) {

        header.setHeightInPoints(28);

        for (int i = 0; i < columnCount; i++) {

            Cell cell = header.getCell(i);

            if (cell != null) {
                cell.setCellStyle(headerStyle);
            }

            sheet.autoSizeColumn(i);

            if (sheet.getColumnWidth(i) > 12000) {
                sheet.setColumnWidth(i, 12000);
            }

            if (sheet.getColumnWidth(i) < 3500) {
                sheet.setColumnWidth(i, 3500);
            }
        }

        sheet.createFreezePane(0, 1);

        sheet.setAutoFilter(
                new org.apache.poi.ss.util.CellRangeAddress(
                        0,
                        Math.max(0, sheet.getLastRowNum()),
                        0,
                        columnCount - 1
                )
        );
    }

    private byte[] workbookToBytes(Workbook workbook)
            throws IOException {

        try (ByteArrayOutputStream output =
                     new ByteArrayOutputStream()) {

            workbook.write(output);
            return output.toByteArray();
        }
    }

    private String safe(Object value) {
        return value == null ? "" : value.toString();
    }

    // ==========================================
    // 1. STUDENTS REPORT
    // ==========================================

    public byte[] exportStudents() throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Students");
            CellStyle headerStyle = createHeaderStyle(workbook);

            String[] headers = {
                    "Student ID",
                    "Name",
                    "Email",
                    "Phone",
                    "College",
                    "Department",
                    "Graduation Year",
                    "Resume File",
                    "Skills",
                    "Account Status"
            };

            Row header = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            List<User> students =
                    userRepository.findByRole("STUDENT");

            int rowNumber = 1;

            for (User student : students) {

                Row row = sheet.createRow(rowNumber++);

                StudentProfile profile =
                        studentProfileRepository
                                .findByUser(student)
                                .orElse(null);

                List<StudentSkill> skills =
                        studentSkillRepository.findByUser(student);

                String skillNames = skills.stream()
                        .map(StudentSkill::getSkillName)
                        .filter(name ->
                                name != null && !name.isBlank())
                        .collect(Collectors.joining(", "));

                setCell(row, 0, safe(student.getId()));
                setCell(row, 1, student.getName());
                setCell(row, 2, student.getEmail());
                setCell(row, 3, student.getPhone());

                setCell(row, 4,
                        profile != null
                                ? profile.getCollege() : "");

                setCell(row, 5,
                        profile != null
                                ? profile.getDepartment() : "");

                setCell(row, 6,
                        profile != null
                                ? safe(profile.getGraduationYear()) : "");

                setCell(row, 7,
                        profile != null
                                ? profile.getResumeFileName() : "");

                setCell(row, 8, skillNames);

                setCell(row, 9,
                        Boolean.TRUE.equals(student.getActive())
                                ? "Active" : "Inactive");
            }

            formatSheet(
                    sheet,
                    header,
                    headerStyle,
                    headers.length
            );

            return workbookToBytes(workbook);
        }
    }

    // ==========================================
    // 2. RECRUITERS REPORT
    // ==========================================

    public byte[] exportRecruiters() throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Recruiters");
            CellStyle headerStyle = createHeaderStyle(workbook);

            String[] headers = {
                    "Recruiter ID",
                    "Name",
                    "Email",
                    "Phone",
                    "Internships Posted",
                    "Account Status"
            };

            Row header = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            List<User> recruiters =
                    userRepository.findByRole("RECRUITER");

            int rowNumber = 1;

            for (User recruiter : recruiters) {

                Row row = sheet.createRow(rowNumber++);

                int internshipCount =
                        internshipRepository
                                .findByRecruiter(recruiter)
                                .size();

                setCell(row, 0, safe(recruiter.getId()));
                setCell(row, 1, recruiter.getName());
                setCell(row, 2, recruiter.getEmail());
                setCell(row, 3, recruiter.getPhone());
                setCell(row, 4,
                        String.valueOf(internshipCount));

                setCell(row, 5,
                        Boolean.TRUE.equals(recruiter.getActive())
                                ? "Active" : "Inactive");
            }

            formatSheet(
                    sheet,
                    header,
                    headerStyle,
                    headers.length
            );

            return workbookToBytes(workbook);
        }
    }

    // ==========================================
    // 3. INTERNSHIPS REPORT
    // ==========================================

    public byte[] exportInternships() throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Internships");
            CellStyle headerStyle = createHeaderStyle(workbook);

            String[] headers = {
                    "Internship ID",
                    "Internship Title",
                    "Company Name",
                    "Recruiter Name",
                    "Description",
                    "Required Skills",
                    "Location",
                    "Application Deadline"
            };

            Row header = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            List<Internship> internships =
                    internshipRepository
                            .findAllByOrderByIdDesc();

            int rowNumber = 1;

            for (Internship internship : internships) {

                Row row = sheet.createRow(rowNumber++);

                setCell(row, 0, safe(internship.getId()));
                setCell(row, 1, internship.getTitle());
                setCell(row, 2, internship.getCompanyName());

                setCell(row, 3,
                        internship.getRecruiter() != null
                                ? internship.getRecruiter().getName()
                                : "");

                setCell(row, 4, internship.getDescription());
                setCell(row, 5, internship.getRequiredSkills());
                setCell(row, 6, internship.getLocation());

                setCell(row, 7,
                        internship.getApplicationDeadline() != null
                                ? internship.getApplicationDeadline().toString()
                                : "");
            }

            formatSheet(
                    sheet,
                    header,
                    headerStyle,
                    headers.length
            );

            return workbookToBytes(workbook);
        }
    }

    // ==========================================
    // 4. APPLICATIONS REPORT
    // ==========================================

    public byte[] exportApplications() throws IOException {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Applications");
            CellStyle headerStyle = createHeaderStyle(workbook);

            String[] headers = {
                    "Application ID",
                    "Student Name",
                    "Student Email",
                    "Internship Title",
                    "Company Name",
                    "Recruiter Name",
                    "Application Date",
                    "Application Status"
            };

            Row header = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            List<InternshipApplication> applications =
                    applicationRepository.findAll();

            int rowNumber = 1;

            for (InternshipApplication application : applications) {

                Row row = sheet.createRow(rowNumber++);

                User student = application.getStudent();
                Internship internship = application.getInternship();

                setCell(row, 0, safe(application.getId()));

                setCell(row, 1,
                        student != null
                                ? student.getName() : "");

                setCell(row, 2,
                        student != null
                                ? student.getEmail() : "");

                setCell(row, 3,
                        internship != null
                                ? internship.getTitle() : "");

                setCell(row, 4,
                        internship != null
                                ? internship.getCompanyName() : "");

                setCell(row, 5,
                        internship != null
                                && internship.getRecruiter() != null
                                ? internship.getRecruiter().getName()
                                : "");

                setCell(row, 6,
                        safe(application.getAppliedAt()));

                setCell(row, 7,
                        safe(application.getStatus()));
            }

            formatSheet(
                    sheet,
                    header,
                    headerStyle,
                    headers.length
            );

            return workbookToBytes(workbook);
        }
    }
}
