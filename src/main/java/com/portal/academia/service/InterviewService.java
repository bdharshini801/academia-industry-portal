
package com.portal.academia.service;

import com.portal.academia.entity.Interview;
import com.portal.academia.entity.InternshipApplication;
import com.portal.academia.entity.User;

import com.portal.academia.repository.InterviewRepository;
import com.portal.academia.repository.InternshipApplicationRepository;
import com.portal.academia.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final InternshipApplicationRepository applicationRepository;
    private final UserRepository userRepository;

    public InterviewService(
            InterviewRepository interviewRepository,
            InternshipApplicationRepository applicationRepository,
            UserRepository userRepository) {

        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    // Verify that the account exists, has the correct role and is active.
    private User validateUser(Long userId, String expectedRole) {

        if (userId == null) {
            throw new IllegalArgumentException("Invalid user account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User account not found"));

        if (!expectedRole.equals(user.getRole())) {
            throw new IllegalStateException("Unauthorized account role");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalStateException("Your account is inactive");
        }

        return user;
    }

    // Validate an online meeting URL.
    private void validateMeetingLink(String meetingLink) {

        if (meetingLink == null || meetingLink.isBlank()) {
            throw new IllegalArgumentException(
                    "Meeting link is required for online interviews");
        }

        try {
            URI uri = URI.create(meetingLink.trim());

            String scheme = uri.getScheme();

            if (scheme == null ||
                    !(scheme.equalsIgnoreCase("https") ||
                      scheme.equalsIgnoreCase("http")) ||
                    uri.getHost() == null) {

                throw new IllegalArgumentException("Invalid meeting link");
            }

        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid meeting link");
        }
    }

    // 1. Schedule a new interview
    @Transactional
    public Interview scheduleInterview(
            Long applicationId,
            Long recruiterId,
            Integer roundNumber,
            LocalDateTime interviewDateTime,
            String interviewMode,
            String meetingLink,
            String location,
            String instructions) {

        User recruiter = validateUser(recruiterId, "RECRUITER");

        if (applicationId == null) {
            throw new IllegalArgumentException("Invalid application");
        }

        InternshipApplication application =
                applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found"));

        if (application.getInternship() == null ||
                application.getInternship().getRecruiter() == null ||
                !Objects.equals(
                        application.getInternship().getRecruiter().getId(),
                        recruiter.getId())) {

            throw new IllegalStateException(
                    "You are not authorized to schedule this interview");
        }

        if (!"ACCEPTED".equalsIgnoreCase(application.getStatus())) {
            throw new IllegalStateException(
                    "Interview can only be scheduled for accepted applications");
        }

        if (roundNumber == null || roundNumber < 1) {
            throw new IllegalArgumentException("Invalid interview round");
        }

        if (interviewDateTime == null ||
                !interviewDateTime.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "Interview date and time must be in the future");
        }

        if (interviewMode == null ||
                !(interviewMode.equalsIgnoreCase("ONLINE") ||
                  interviewMode.equalsIgnoreCase("OFFLINE"))) {

            throw new IllegalArgumentException("Invalid interview mode");
        }

        String mode = interviewMode.trim().toUpperCase();

        if ("ONLINE".equals(mode)) {
            validateMeetingLink(meetingLink);
        }

        if ("OFFLINE".equals(mode) &&
                (location == null || location.isBlank())) {

            throw new IllegalArgumentException(
                    "Interview location is required for offline interviews");
        }

        if (instructions != null && instructions.length() > 2000) {
            throw new IllegalArgumentException(
                    "Instructions cannot exceed 2000 characters");
        }

        if (interviewRepository.existsByApplicationAndRoundNumber(
                application, roundNumber)) {

            throw new IllegalStateException(
                    "This interview round is already scheduled");
        }

        Interview interview = new Interview();

        interview.setApplication(application);
        interview.setRoundNumber(roundNumber);
        interview.setInterviewDateTime(interviewDateTime);
        interview.setInterviewMode(mode);
        interview.setMeetingLink(
                "ONLINE".equals(mode) ? meetingLink.trim() : null);
        interview.setLocation(
                "OFFLINE".equals(mode) ? location.trim() : null);
        interview.setInstructions(
                instructions == null ? null : instructions.trim());
        interview.setStatus("SCHEDULED");
        interview.setResult("PENDING");

        return interviewRepository.save(interview);
    }

    // 2. Get interviews for a student
    @Transactional(readOnly = true)
    public List<Interview> getStudentInterviews(Long studentId) {

        User student = validateUser(studentId, "STUDENT");

        return interviewRepository
                .findByApplication_StudentOrderByInterviewDateTimeAsc(student);
    }

    // 3. Get interviews for a recruiter
    @Transactional(readOnly = true)
    public List<Interview> getRecruiterInterviews(Long recruiterId) {

        User recruiter = validateUser(recruiterId, "RECRUITER");

        return interviewRepository
                .findByApplication_Internship_RecruiterOrderByInterviewDateTimeAsc(
                        recruiter);
    }

    // 4. Reschedule an interview
    @Transactional
    public Interview rescheduleInterview(
            Long interviewId,
            Long recruiterId,
            LocalDateTime newDateTime) {

        Interview interview = getRecruiterInterview(
                interviewId, recruiterId);

        if (!"SCHEDULED".equals(interview.getStatus())) {
            throw new IllegalStateException(
                    "Only scheduled interviews can be rescheduled");
        }

        if (newDateTime == null ||
                !newDateTime.isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "New interview date must be in the future");
        }

        interview.setInterviewDateTime(newDateTime);

        return interviewRepository.save(interview);
    }

    // 5. Cancel an interview
    @Transactional
    public void cancelInterview(Long interviewId, Long recruiterId) {

        Interview interview = getRecruiterInterview(
                interviewId, recruiterId);

        if (!"SCHEDULED".equals(interview.getStatus())) {
            throw new IllegalStateException(
                    "Only scheduled interviews can be cancelled");
        }

        interview.setStatus("CANCELLED");
        interviewRepository.save(interview);
    }

    // 6. Update interview result
    @Transactional
    public Interview updateInterviewResult(
            Long interviewId,
            Long recruiterId,
            String result) {

        Interview interview = getRecruiterInterview(
                interviewId, recruiterId);

        if (!"SCHEDULED".equals(interview.getStatus())) {
            throw new IllegalStateException(
                    "Result can only be updated for scheduled interviews");
        }

        if (result == null ||
                !(result.equalsIgnoreCase("SELECTED") ||
                  result.equalsIgnoreCase("REJECTED"))) {

            throw new IllegalArgumentException("Invalid interview result");
        }

        interview.setResult(result.trim().toUpperCase());
        interview.setStatus("COMPLETED");

        return interviewRepository.save(interview);
    }

    // 7. Verify recruiter ownership before managing an interview
    private Interview getRecruiterInterview(
            Long interviewId,
            Long recruiterId) {

        User recruiter = validateUser(recruiterId, "RECRUITER");

        if (interviewId == null) {
            throw new IllegalArgumentException("Invalid interview ID");
        }

        Interview interview = interviewRepository.findById(interviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Interview not found"));

        if (interview.getApplication() == null ||
                interview.getApplication().getInternship() == null ||
                interview.getApplication().getInternship().getRecruiter() == null ||
                !Objects.equals(
                        interview.getApplication().getInternship()
                                .getRecruiter().getId(),
                        recruiter.getId())) {

            throw new IllegalStateException(
                    "You are not authorized to manage this interview");
        }

        return interview;
    }
}
