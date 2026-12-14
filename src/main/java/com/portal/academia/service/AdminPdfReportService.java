
package com.portal.academia.service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import com.portal.academia.entity.*;
import com.portal.academia.repository.*;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdminPdfReportService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentSkillRepository studentSkillRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipApplicationRepository applicationRepository;

    public AdminPdfReportService(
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

    // STUDENT PDF REPORT
    public byte[] exportStudents() {

        List<String[]> rows = new ArrayList<>();

        List<User> students = userRepository.findAll()
                .stream()
                .filter(user -> "STUDENT".equalsIgnoreCase(user.getRole()))
                .toList();

        Map<Long, StudentProfile> profiles =
                studentProfileRepository.findAll()
                        .stream()
                        .collect(Collectors.toMap(
                                profile -> profile.getUser().getId(),
                                profile -> profile,
                                (first, second) -> first
                        ));

        Map<Long, List<String>> skills = studentSkillRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        skill -> skill.getUser().getId(),
                        Collectors.mapping(
                                StudentSkill::getSkillName,
                                Collectors.toList()
                        )
                ));

        for (User student : students) {

            StudentProfile profile = profiles.get(student.getId());

            rows.add(new String[]{
                    String.valueOf(student.getId()),
                    student.getName(),
                    student.getEmail(),
                    student.getPhone(),
                    profile != null ? profile.getCollege() : "",
                    profile != null ? profile.getDepartment() : "",
                    profile != null && profile.getGraduationYear() != null
                            ? String.valueOf(profile.getGraduationYear()) : "",
                    String.join(", ", skills.getOrDefault(
                            student.getId(), Collections.emptyList())),
                    profile != null ? profile.getResumeFileName() : "",
                    String.valueOf(student.getActive())
            });
        }

        return createPdf(
                "Student Report",
                new String[]{"ID", "Name", "Email", "Phone", "College",
                        "Department", "Graduation Year", "Skills",
                        "Resume", "Active"},
                rows
        );
    }

    // RECRUITER PDF REPORT
    public byte[] exportRecruiters() {

        List<String[]> rows = new ArrayList<>();

        List<User> recruiters = userRepository.findAll()
                .stream()
                .filter(user -> "RECRUITER".equalsIgnoreCase(user.getRole()))
                .toList();

        for (User recruiter : recruiters) {

            rows.add(new String[]{
                    String.valueOf(recruiter.getId()),
                    recruiter.getName(),
                    recruiter.getEmail(),
                    recruiter.getPhone(),
                    String.valueOf(recruiter.getActive())
            });
        }

        return createPdf(
                "Recruiter Report",
                new String[]{"ID", "Name", "Email", "Phone", "Active"},
                rows
        );
    }

    // INTERNSHIP PDF REPORT
    public byte[] exportInternships() {

        List<String[]> rows = new ArrayList<>();

        for (Internship internship : internshipRepository.findAll()) {

            User recruiter = internship.getRecruiter();

            rows.add(new String[]{
                    String.valueOf(internship.getId()),
                    internship.getTitle(),
                    internship.getCompanyName(),
                    recruiter != null ? recruiter.getName() : "",
                    recruiter != null ? recruiter.getEmail() : "",
                    internship.getRequiredSkills(),
                    internship.getLocation(),
                    internship.getApplicationDeadline() != null
                            ? internship.getApplicationDeadline().toString() : ""
            });
        }

        return createPdf(
                "Internship Report",
                new String[]{"ID", "Title", "Company", "Recruiter",
                        "Recruiter Email", "Required Skills", "Location",
                        "Deadline"},
                rows
        );
    }

    // APPLICATION PDF REPORT
    public byte[] exportApplications() {

        List<String[]> rows = new ArrayList<>();

        for (InternshipApplication application : applicationRepository.findAll()) {

            User student = application.getStudent();
            Internship internship = application.getInternship();
            User recruiter = internship != null
                    ? internship.getRecruiter() : null;

            rows.add(new String[]{
                    String.valueOf(application.getId()),
                    student != null ? student.getName() : "",
                    student != null ? student.getEmail() : "",
                    internship != null ? internship.getTitle() : "",
                    internship != null ? internship.getCompanyName() : "",
                    recruiter != null ? recruiter.getName() : "",
                    application.getAppliedAt() != null
                            ? application.getAppliedAt().toString() : "",
                    application.getStatus()
            });
        }

        return createPdf(
                "Application Report",
                new String[]{"ID", "Student", "Student Email",
                        "Internship", "Company", "Recruiter",
                        "Applied Date", "Status"},
                rows
        );
    }

    // COMMON PDF GENERATION METHOD
    private byte[] createPdf(
            String title,
            String[] headers,
            List<String[]> rows) {

        try (ByteArrayOutputStream outputStream =
                     new ByteArrayOutputStream()) {

            Document document = new Document(PageSize.A4.rotate());

            PdfWriter.getInstance(document, outputStream);

            document.open();

            Font titleFont = new Font(
                    Font.HELVETICA, 18, Font.BOLD
            );

            Font headerFont = new Font(
                    Font.HELVETICA, 9, Font.BOLD
            );

            Font dataFont = new Font(
                    Font.HELVETICA, 8, Font.NORMAL
            );

            Paragraph heading = new Paragraph(title, titleFont);
            heading.setAlignment(Element.ALIGN_CENTER);
            heading.setSpacingAfter(20);

            document.add(heading);

            Paragraph date = new Paragraph(
                    "Generated by Academia Connect Admin",
                    new Font(Font.HELVETICA, 9)
            );

            date.setSpacingAfter(15);
            document.add(date);

            PdfPTable table = new PdfPTable(headers.length);
            table.setWidthPercentage(100);
            table.setSplitRows(true);

            for (String header : headers) {

                PdfPCell cell = new PdfPCell(
                        new Phrase(header, headerFont)
                );

                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(6);
                cell.setBackgroundColor(new java.awt.Color(220, 230, 240));

                table.addCell(cell);
            }

            for (String[] row : rows) {

                for (String value : row) {

                    PdfPCell cell = new PdfPCell(
                            new Phrase(
                                    value != null ? value : "",
                                    dataFont
                            )
                    );

                    cell.setPadding(5);
                    table.addCell(cell);
                }
            }

            document.add(table);
            document.close();

            return outputStream.toByteArray();

        } catch (Exception exception) {

            throw new RuntimeException(
                    "Unable to generate PDF report: "
                            + exception.getMessage(),
                    exception
            );
        }
    }
}
