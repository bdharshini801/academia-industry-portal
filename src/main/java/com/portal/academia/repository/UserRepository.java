
package com.portal.academia.repository;

import com.portal.academia.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Count users based on their role
    long countByRole(String role);

    List<User> findByRole(String role);

    // Count active and inactive accounts
    long countByActiveTrue();

    long countByActiveFalse();
}
