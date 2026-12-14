
package com.portal.academia.service;

import com.portal.academia.entity.Internship;
import com.portal.academia.entity.User;

import com.portal.academia.repository.InternshipRepository;
import com.portal.academia.repository.UserRepository;
import com.portal.academia.repository.InternshipApplicationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final UserRepository userRepository;
    private final InternshipApplicationRepository applicationRepository;

    public InternshipService(
            InternshipRepository internshipRepository,
            UserRepository userRepository,
            InternshipApplicationRepository applicationRepository) {

        this.internshipRepository = internshipRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    // Validate recruiter account
    private User validateRecruiter(Long recruiterId) {

        if (recruiterId == null) {
            throw new IllegalArgumentException(
                    "Invalid recruiter account!");
        }

        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Recruiter not found!"));

        if (!"RECRUITER".equals(recruiter.getRole())) {
            throw new IllegalArgumentException(
                    "Only recruiters can perform this operation!");
        }

        if (!Boolean.TRUE.equals(recruiter.getActive())) {
            throw new IllegalStateException(
                    "Your account is inactive. Please contact the administrator!");
        }

        return recruiter;
    }

    // Add a new internship
    @Transactional
    public Internship addInternship(
            Long recruiterId,
            Internship internship) {

        User recruiter = validateRecruiter(recruiterId);

        if (internship == null) {
            throw new IllegalArgumentException(
                    "Invalid internship details!");
        }

        if (internship.getCompanyName() == null ||
                internship.getCompanyName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Company name is required!");
        }

        if (internship.getTitle() == null ||
                internship.getTitle().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Internship title is required!");
        }

        if (internship.getDescription() == null ||
                internship.getDescription().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Internship description is required!");
        }

        if (internship.getRequiredSkills() == null ||
                internship.getRequiredSkills().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Required skills are required!");
        }

        if (internship.getLocation() == null ||
                internship.getLocation().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Internship location is required!");
        }

        if (internship.getApplicationDeadline() == null ||
                internship.getApplicationDeadline()
                        .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Please select a valid application deadline!");
        }

        // Do not allow clients to assign an internship
        // to another recruiter.
        internship.setId(null);
        internship.setRecruiter(recruiter);

        internship.setCompanyName(
                internship.getCompanyName().trim());

        internship.setTitle(
                internship.getTitle().trim());

        internship.setDescription(
                internship.getDescription().trim());

        internship.setRequiredSkills(
                internship.getRequiredSkills().trim());

        internship.setLocation(
                internship.getLocation().trim());

        return internshipRepository.save(internship);
    }

    // Get internships belonging to a recruiter
    @Transactional(readOnly = true)
    public List<Internship> getRecruiterInternships(
            Long recruiterId) {

        User recruiter = validateRecruiter(recruiterId);

        return internshipRepository.findByRecruiter(recruiter);
    }

    // Get all available internships for browsing
    @Transactional(readOnly = true)
    public List<Internship> getAllInternships() {

        return internshipRepository.findAllByOrderByIdDesc();
    }

    // Delete an internship owned by the recruiter
    @Transactional
    public void deleteInternship(
            Long recruiterId,
            Long internshipId) {

        User recruiter = validateRecruiter(recruiterId);

        if (internshipId == null) {
            throw new IllegalArgumentException(
                    "Invalid internship ID!");
        }

        Internship internship = internshipRepository.findById(internshipId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Internship not found!"));

        // Verify internship ownership
        if (internship.getRecruiter() == null ||
                !Objects.equals(
                        internship.getRecruiter().getId(),
                        recruiter.getId())) {

            throw new IllegalArgumentException(
                    "You cannot delete another recruiter's internship!");
        }

        // Preserve internships that have student applications
        if (applicationRepository.existsByInternshipId(internshipId)) {

            throw new IllegalArgumentException(
                    "This internship cannot be deleted because students have already applied for it!");
        }

        internshipRepository.delete(internship);
    }
}
