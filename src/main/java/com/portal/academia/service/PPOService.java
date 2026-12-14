
package com.portal.academia.service;

import com.portal.academia.entity.*;
import com.portal.academia.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class PPOService {

    private final MentorEvaluationRepository mentorEvaluationRepository;
    private final PPORecordRepository ppoRecordRepository;
    private final InternshipPerformanceTrackingRepository performanceRepository;
    private final UserRepository userRepository;
    private final InternshipApplicationRepository applicationRepository;

    public PPOService(
            MentorEvaluationRepository mentorEvaluationRepository,
            PPORecordRepository ppoRecordRepository,
            InternshipPerformanceTrackingRepository performanceRepository,
            UserRepository userRepository,
            InternshipApplicationRepository applicationRepository) {

        this.mentorEvaluationRepository = mentorEvaluationRepository;
        this.ppoRecordRepository = ppoRecordRepository;
        this.performanceRepository = performanceRepository;
        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
    }

    // Validate user identity, role and account status
    private User validateUser(Long userId, String expectedRole) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        if (!expectedRole.equals(user.getRole())) {
            throw new SecurityException("Unauthorized access.");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new SecurityException("Your account is inactive.");
        }

        return user;
    }

    // Verify recruiter owns the application
    private InternshipApplication validateRecruiterApplication(
            Long recruiterId,
            InternshipApplication application) {

        User recruiter = validateUser(recruiterId, "RECRUITER");

        if (application == null || application.getId() == null) {
            throw new IllegalArgumentException(
                    "Valid application is required.");
        }

        InternshipApplication savedApplication =
                applicationRepository.findById(application.getId())
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Application not found."));

        if (savedApplication.getInternship() == null
                || savedApplication.getInternship().getRecruiter() == null
                || !Objects.equals(
                        savedApplication.getInternship()
                                .getRecruiter().getId(),
                        recruiter.getId())) {

            throw new SecurityException(
                    "You are not authorized to manage this application.");
        }

        User student = savedApplication.getStudent();

        if (student == null || !Boolean.TRUE.equals(student.getActive())
                || !"STUDENT".equals(student.getRole())) {
            throw new IllegalStateException(
                    "Student account is inactive or invalid.");
        }

        return savedApplication;
    }

    // Save mentor evaluation
    @Transactional
    public MentorEvaluation saveMentorEvaluation(
            Long recruiterId,
            InternshipApplication application,
            String mentorName,
            Integer technical,
            Integer communication,
            Integer teamwork,
            Integer problemSolving,
            Integer punctuality,
            String feedback) {

        InternshipApplication savedApplication =
                validateRecruiterApplication(recruiterId, application);

        validateRating(technical);
        validateRating(communication);
        validateRating(teamwork);
        validateRating(problemSolving);
        validateRating(punctuality);

        if (mentorName == null || mentorName.isBlank()) {
            throw new IllegalArgumentException("Mentor name is required.");
        }

        MentorEvaluation evaluation =
                mentorEvaluationRepository
                        .findByApplication(savedApplication)
                        .orElse(new MentorEvaluation());

        evaluation.setApplication(savedApplication);
        evaluation.setMentorName(mentorName.trim());
        evaluation.setTechnicalSkillsRating(technical);
        evaluation.setCommunicationRating(communication);
        evaluation.setTeamworkRating(teamwork);
        evaluation.setProblemSolvingRating(problemSolving);
        evaluation.setPunctualityRating(punctuality);
        evaluation.setFeedback(feedback);

        double average = (
                technical + communication + teamwork
                + problemSolving + punctuality
        ) / 5.0;

        evaluation.setOverallRating(average);

        return mentorEvaluationRepository.save(evaluation);
    }

    // Save internship performance
    @Transactional
    public InternshipPerformance savePerformance(
            Long recruiterId,
            InternshipApplication application,
            Double attendance,
            Integer totalTasks,
            Integer completedTasks,
            String remarks) {

        InternshipApplication savedApplication =
                validateRecruiterApplication(recruiterId, application);

        if (!"ACCEPTED".equals(savedApplication.getStatus())) {
            throw new IllegalStateException(
                    "Performance can only be recorded for accepted applications.");
        }

        if (attendance == null || !Double.isFinite(attendance)
                || attendance < 0 || attendance > 100) {
            throw new IllegalArgumentException(
                    "Attendance must be between 0 and 100.");
        }

        if (totalTasks == null || totalTasks < 0
                || completedTasks == null
                || completedTasks < 0
                || completedTasks > totalTasks) {
            throw new IllegalArgumentException(
                    "Please enter valid task counts.");
        }

        double completion = totalTasks == 0
                ? 0.0
                : completedTasks * 100.0 / totalTasks;

        double score = (attendance + completion) / 2.0;

        InternshipPerformance performance =
                performanceRepository
                        .findByApplication(savedApplication)
                        .orElse(new InternshipPerformance());

        performance.setApplication(savedApplication);
        performance.setAttendancePercentage(attendance);
        performance.setTotalTasks(totalTasks);
        performance.setCompletedTasks(completedTasks);
        performance.setProjectCompletionPercentage(completion);
        performance.setPerformanceScore(score);
        performance.setPerformanceRemarks(remarks);

        return performanceRepository.save(performance);
    }

    // Create or update PPO record
    @Transactional
    public PPORecord createPPORecord(
            Long recruiterId,
            InternshipApplication application,
            String jobRole,
            String employmentType,
            Double annualPackage,
            java.time.LocalDate offerDate,
            java.time.LocalDate joiningDate,
            String recruiterRemarks) {

        InternshipApplication savedApplication =
                validateRecruiterApplication(recruiterId, application);

        if (!"ACCEPTED".equals(savedApplication.getStatus())) {
            throw new IllegalStateException(
                    "PPO can only be created for accepted applications.");
        }

        if (jobRole == null || jobRole.isBlank()
                || jobRole.length() > 150) {
            throw new IllegalArgumentException("Valid job role is required.");
        }

        if (annualPackage != null
                && (!Double.isFinite(annualPackage) || annualPackage < 0)) {
            throw new IllegalArgumentException(
                    "Please enter a valid package.");
        }

        if (joiningDate != null && offerDate == null) {
            throw new IllegalArgumentException(
                    "Offer date is required when joining date is provided.");
        }

        if (offerDate != null && joiningDate != null
                && joiningDate.isBefore(offerDate)) {
            throw new IllegalArgumentException(
                    "Joining date cannot be before offer date.");
        }

        PPORecord record = ppoRecordRepository
                .findByApplication(savedApplication)
                .orElse(new PPORecord());

        if (record.getId() != null
                && !"OFFERED".equals(record.getStatus())) {
            throw new IllegalStateException(
                    "This PPO record can no longer be modified.");
        }

        record.setApplication(savedApplication);
        record.setStatus("OFFERED");
        record.setJobRole(jobRole.trim());
        record.setEmploymentType(employmentType);
        record.setAnnualPackage(annualPackage);
        record.setOfferDate(offerDate);
        record.setJoiningDate(joiningDate);
        record.setRecruiterRemarks(recruiterRemarks);

        return ppoRecordRepository.save(record);
    }

    // Student responds to PPO
    @Transactional
    public PPORecord respondToPPO(
            Long studentId, Long ppoId, String decision) {

        User student = validateUser(studentId, "STUDENT");

        if (!"ACCEPTED".equals(decision)
                && !"DECLINED".equals(decision)) {
            throw new IllegalArgumentException(
                    "Decision must be ACCEPTED or DECLINED.");
        }

        if (ppoId == null) {
            throw new IllegalArgumentException("PPO ID is required.");
        }

        PPORecord record = ppoRecordRepository.findById(ppoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("PPO record not found."));

        if (record.getApplication() == null
                || record.getApplication().getStudent() == null
                || !Objects.equals(
                        record.getApplication().getStudent().getId(),
                        student.getId())) {
            throw new SecurityException(
                    "You are not authorized to respond to this PPO.");
        }

        if (!"OFFERED".equals(record.getStatus())
                || record.getStudentDecision() != null) {
            throw new IllegalStateException(
                    "This PPO cannot receive another response.");
        }

        record.setStudentDecision(decision);

        return ppoRecordRepository.save(record);
    }

    // Mark student as joined
    @Transactional
    public PPORecord markAsJoined(Long recruiterId, Long ppoId) {

        User recruiter = validateUser(recruiterId, "RECRUITER");

        if (ppoId == null) {
            throw new IllegalArgumentException("PPO ID is required.");
        }

        PPORecord record = ppoRecordRepository.findById(ppoId)
                .orElseThrow(() ->
                        new IllegalArgumentException("PPO record not found."));

        if (record.getApplication() == null
                || record.getApplication().getInternship() == null
                || record.getApplication().getInternship().getRecruiter() == null
                || !Objects.equals(
                        record.getApplication().getInternship()
                                .getRecruiter().getId(),
                        recruiter.getId())) {
            throw new SecurityException(
                    "You are not authorized to update this PPO.");
        }

        if (!"ACCEPTED".equals(record.getStudentDecision())) {
            throw new IllegalStateException(
                    "Student must accept the PPO before joining.");
        }

        if ("JOINED".equals(record.getConversionStatus())) {
            throw new IllegalStateException(
                    "Student is already marked as joined.");
        }

        record.setConversionStatus("JOINED");

        return ppoRecordRepository.save(record);
    }

    private void validateRating(Integer rating) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                    "Ratings must be between 1 and 5.");
        }
    }
}
