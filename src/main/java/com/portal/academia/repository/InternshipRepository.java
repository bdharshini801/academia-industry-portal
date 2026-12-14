package com.portal.academia.repository;

import com.portal.academia.entity.Internship;
import com.portal.academia.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InternshipRepository extends JpaRepository<Internship, Long> {

    List<Internship> findByRecruiter(User recruiter);

    List<Internship> findAllByOrderByIdDesc();

}
