
package com.portal.academia.repository;

import com.portal.academia.entity.MentorEvaluation;
import com.portal.academia.entity.InternshipApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MentorEvaluationRepository
        extends JpaRepository<MentorEvaluation, Long> {

    Optional<MentorEvaluation> findByApplication(
        InternshipApplication application
    );

    boolean existsByApplication(
        InternshipApplication application
    );
}

