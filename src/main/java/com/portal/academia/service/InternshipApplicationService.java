
package com.portal.academia.service;

import com.portal.academia.entity.Internship;
import com.portal.academia.entity.InternshipApplication;
import com.portal.academia.entity.User;

import com.portal.academia.repository.InternshipApplicationRepository;
import com.portal.academia.repository.InternshipRepository;
import com.portal.academia.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class InternshipApplicationService {

    private final InternshipApplicationRepository applicationRepository;
    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;

    public InternshipApplicationService(
            InternshipApplicationRepository applicationRepository,
            InternshipRepository internshipRepository,
            UserRepository userRepository) {

        this.applicationRepository = applicationRepository;
        this.internshipRepository = internshipRepository;
        this.userRepository = userRepository;
    }

    // Validate account, role and active status
    private User validateUser(Long userId, String expectedRole) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "Invalid user account!");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found!"));

        if (!expectedRole.equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "You are not authorized to perform this operation!");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalStateException(
                    "Your account is inactive. Please contact the administrator!");
        }

        return user;
    }

    // Student applies for internship
    @Transactional
    public InternshipApplication applyForInternship(
            Long studentId, Long internshipId) {

        User student = validateUser(studentId, "STUDENT");

        if (internshipId == null) {
            throw new IllegalArgumentException(
                    "Invalid internship ID!");
        }

        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Internship not found!"));

        if (internship.getRecruiter() == null ||
                !Boolean.TRUE.equals(
                        internship.getRecruiter().getActive())) {

            throw new IllegalStateException(
                    "This internship is currently unavailable!");
        }

        if (internship.getApplicationDeadline() == null ||
                internship.getApplicationDeadline()
                        .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Application deadline has passed!");
        }

        if (applicationRepository.existsByStudentAndInternship(
                student, internship)) {

            throw new IllegalArgumentException(
                    "You have already applied for this internship!");
        }

        InternshipApplication application =
                new InternshipApplication();

        application.setStudent(student);
        application.setInternship(internship);
        application.setStatus("PENDING");

        return applicationRepository.save(application);
    }

    // Get applications submitted by student
    @Transactional(readOnly = true)
    public List<InternshipApplication> getStudentApplications(
            Long studentId) {

        User student = validateUser(studentId, "STUDENT");

        return applicationRepository.findByStudent(student);
    }

    // Get applications received by recruiter
    @Transactional(readOnly = true)
    public List<InternshipApplication> getRecruiterApplications(
            Long recruiterId) {

        User recruiter = validateUser(recruiterId, "RECRUITER");

        return applicationRepository
                .findByInternship_Recruiter(recruiter);
    }

    // Accept or reject an application
    @Transactional
    public void updateApplicationStatus(
            Long applicationId,
            Long recruiterId,
            String status) {

        User recruiter = validateUser(recruiterId, "RECRUITER");

        if (applicationId == null) {
            throw new IllegalArgumentException(
                    "Invalid application ID!");
        }

        if (status == null ||
                (!"ACCEPTED".equals(status) &&
                 !"REJECTED".equals(status))) {

            throw new IllegalArgumentException(
                    "Invalid application status!");
        }

        InternshipApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Application not found!"));

        // Verify internship ownership
        if (application.getInternship() == null ||
                application.getInternship().getRecruiter() == null ||
                !Objects.equals(
                        application.getInternship()
                                .getRecruiter().getId(),
                        recruiter.getId())) {

            throw new IllegalArgumentException(
                    "You cannot update this application!");
        }

        // Check that the student account is still active
        User student = application.getStudent();

        if (student == null ||
                !Boolean.TRUE.equals(student.getActive())) {

            throw new IllegalStateException(
                    "The student account is inactive!");
        }

        application.setStatus(status);

        applicationRepository.save(application);
    }
}
