
package com.portal.academia.service;

import com.portal.academia.entity.*;
import com.portal.academia.repository.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminReportService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipApplicationRepository applicationRepository;

    public AdminReportService(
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

    // 1. STUDENT REPORT
    public byte[] exportStudents() {

        List<User> students = userRepository.findAll()
                .stream()
                .filter(user -> "STUDENT".equalsIgnoreCase(user.getRole()))
                .toList();

        Map<Long, StudentProfile> profiles =
                studentProfileRepository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        p -> p.getUser().getId(),
                        p -> p,
                        (a, b) -> a
                ));

        Map<Long, String> skills = studentSkillRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        s -> s.getUser().getId(),
                        Collectors.mapping(
                                StudentSkill::getSkillName,
                                Collectors.joining(", ")
                        )
                ));

        List<String[]> rows = new ArrayList<>();

        for (User student : students) {

            StudentProfile profile = profiles.get(student.getId());

            rows.add(new String[] {
                    String.valueOf(student.getId()),
                    safe(student.getName()),
                    safe(student.getEmail()),
                    safe(student.getPhone()),
                    profile == null ? "" : safe(profile.getCollege()),
                    profile == null ? "" : safe(profile.getDepartment()),
                    profile == null || profile.getGraduationYear() == null
                            ? ""
                            : String.valueOf(profile.getGraduationYear()),
                    safe(skills.get(student.getId())),
                    profile == null ? "" : safe(profile.getResumeFileName()),
                    Boolean.TRUE.equals(student.getActive()) ? "Active" : "Inactive"
            });
        }

        return createExcel(
                "Student Report",
                new String[] {
                        "Student ID", "Name", "Email", "Phone",
                        "College", "Department", "Graduation Year",
                        "Skills", "Resume", "Account Status"
                },
                rows
        );
    }

    // 2. RECRUITER REPORT
    public byte[] exportRecruiters() {

        List<User> recruiters = userRepository.findAll()
                .stream()
                .filter(user -> "RECRUITER".equalsIgnoreCase(user.getRole()))
                .toList();

        List<String[]> rows = new ArrayList<>();

        for (User recruiter : recruiters) {

            rows.add(new String[] {
                    String.valueOf(recruiter.getId()),
                    safe(recruiter.getName()),
                    safe(recruiter.getEmail()),
                    safe(recruiter.getPhone()),
                    Boolean.TRUE.equals(recruiter.getActive())
                            ? "Active" : "Inactive"
            });
        }

        return createExcel(
                "Recruiter Report",
                new String[] {
                        "Recruiter ID", "Name", "Email",
                        "Phone", "Account Status"
                },
                rows
        );
    }

    // 3. INTERNSHIP REPORT
    public byte[] exportInternships() {

        List<Internship> internships = internshipRepository.findAll();

        List<String[]> rows = new ArrayList<>();

        for (Internship internship : internships) {

            User recruiter = internship.getRecruiter();

            rows.add(new String[] {
                    String.valueOf(internship.getId()),
                    safe(internship.getTitle()),
                    safe(internship.getCompanyName()),
                    recruiter == null ? "" : safe(recruiter.getName()),
                    recruiter == null ? "" : safe(recruiter.getEmail()),
                    safe(internship.getRequiredSkills()),
                    safe(internship.getLocation()),
                    internship.getApplicationDeadline() == null
                            ? ""
                            : internship.getApplicationDeadline().toString()
            });
        }

        return createExcel(
                "Internship Report",
                new String[] {
                        "Internship ID", "Title", "Company",
                        "Recruiter Name", "Recruiter Email",
                        "Required Skills", "Location", "Deadline"
                },
                rows
        );
    }

    // 4. APPLICATION REPORT
    public byte[] exportApplications() {

        List<InternshipApplication> applications =
                applicationRepository.findAll();

        List<String[]> rows = new ArrayList<>();

        for (InternshipApplication application : applications) {

            User student = application.getStudent();
            Internship internship = application.getInternship();

            rows.add(new String[] {
                    String.valueOf(application.getId()),
                    student == null ? "" : safe(student.getName()),
                    student == null ? "" : safe(student.getEmail()),
                    internship == null ? "" : safe(internship.getTitle()),
                    internship == null ? "" : safe(internship.getCompanyName()),
                    internship == null || internship.getRecruiter() == null
                            ? ""
                            : safe(internship.getRecruiter().getName()),
                    application.getAppliedAt() == null
                            ? ""
                            : application.getAppliedAt().toString(),
                    safe(application.getStatus())
            });
        }

        return createExcel(
                "Application Report",
                new String[] {
                        "Application ID", "Student Name", "Student Email",
                        "Internship", "Company", "Recruiter",
                        "Applied Date", "Status"
                },
                rows
        );
    }

    // COMMON EXCEL GENERATOR
    private byte[] createExcel(
            String sheetName,
            String[] headers,
            List<String[]> rows) {

        try (
                Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream =
                        new ByteArrayOutputStream()
        ) {

            Sheet sheet = workbook.createSheet(sheetName);

            // Header style
            CellStyle headerStyle = workbook.createCellStyle();

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(
                    IndexedColors.DARK_BLUE.getIndex()
            );
            headerStyle.setFillPattern(
                    FillPatternType.SOLID_FOREGROUND
            );

            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            // Create header row
            Row headerRow = sheet.createRow(0);

            for (int i = 0; i < headers.length; i++) {

                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Create data rows
            int rowNumber = 1;

            for (String[] data : rows) {

                Row row = sheet.createRow(rowNumber++);

                for (int i = 0; i < data.length; i++) {

                    row.createCell(i).setCellValue(
                            data[i] == null ? "" : data[i]
                    );
                }
            }

            // Adjust column widths
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            sheet.createFreezePane(0, 1);

            workbook.write(outputStream);

            return outputStream.toByteArray();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to generate Excel report", e
            );
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}

