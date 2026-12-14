
package com.portal.academia.repository;

import com.portal.academia.entity.Interview;
import com.portal.academia.entity.InternshipApplication;
import com.portal.academia.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    // Get all interviews for a student
    List<Interview> findByApplication_StudentOrderByInterviewDateTimeAsc(
            User student);

    // Get all interviews created by a recruiter's applications
    List<Interview> findByApplication_Internship_RecruiterOrderByInterviewDateTimeAsc(
            User recruiter);

    // Get interviews for a particular application
    List<Interview> findByApplicationOrderByInterviewDateTimeAsc(
            InternshipApplication application);

    // Check whether an interview round already exists
    boolean existsByApplicationAndRoundNumber(
            InternshipApplication application,
            Integer roundNumber);

    // Count interviews by status
    long countByStatus(String status);

    // Count interviews by result
    long countByResult(String result);
}

