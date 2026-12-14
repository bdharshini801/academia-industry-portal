
package com.portal.academia.repository;

import com.portal.academia.entity.InternshipApplication;
import com.portal.academia.entity.User;
import com.portal.academia.entity.Internship;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InternshipApplicationRepository
        extends JpaRepository<InternshipApplication, Long> {

    boolean existsByStudentAndInternship(
            User student,
            Internship internship
    );

    List<InternshipApplication> findByStudent(User student);

    List<InternshipApplication> findByInternship_Recruiter(User recruiter);

    boolean existsByInternshipId(Long internshipId);

    // Admin Analytics
    long countByStatus(String status);

    // Admin Dashboard - Load applications with related details
    @Query("""
        SELECT a
        FROM InternshipApplication a
        JOIN FETCH a.student
        JOIN FETCH a.internship i
        LEFT JOIN FETCH i.recruiter
        ORDER BY a.id DESC
        """)
    List<InternshipApplication> findAllWithDetails();
}
