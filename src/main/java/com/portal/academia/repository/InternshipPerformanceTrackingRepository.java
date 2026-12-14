
package com.portal.academia.repository;

import com.portal.academia.entity.InternshipPerformance;
import com.portal.academia.entity.InternshipApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InternshipPerformanceTrackingRepository
        extends JpaRepository<InternshipPerformance, Long> {

    Optional<InternshipPerformance> findByApplication(
            InternshipApplication application
    );

    boolean existsByApplication(
            InternshipApplication application
    );
}
