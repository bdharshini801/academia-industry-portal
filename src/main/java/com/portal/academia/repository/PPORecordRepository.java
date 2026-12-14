
package com.portal.academia.repository;

import com.portal.academia.entity.PPORecord;
import com.portal.academia.entity.InternshipApplication;
import com.portal.academia.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PPORecordRepository
        extends JpaRepository<PPORecord, Long> {

    Optional<PPORecord> findByApplication(
            InternshipApplication application
    );

    List<PPORecord> findByApplication_Student(User student);

    List<PPORecord> findByApplication_Internship_Recruiter(
            User recruiter
    );

    long countByStatus(String status);

    long countByStudentDecision(String studentDecision);

    long countByConversionStatus(String conversionStatus);
}

