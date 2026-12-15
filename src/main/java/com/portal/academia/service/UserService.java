
package com.portal.academia.service;

import com.portal.academia.entity.User;
import com.portal.academia.repository.UserRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // Register Student or Recruiter
    @Transactional
    public User registerUser(User user) {

        validateUserDetails(user);

        String role = user.getRole().trim().toUpperCase();

        if (!"STUDENT".equals(role)
                && !"RECRUITER".equals(role)) {

            throw new IllegalArgumentException(
                    "Only Student and Recruiter accounts are allowed.");
        }

        String email = user.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email already registered!");
        }

        User newUser = new User();

        newUser.setName(user.getName().trim());
        newUser.setEmail(email);
        newUser.setPhone(
                user.getPhone() == null
                        ? null
                        : user.getPhone().trim());

        newUser.setRole(role);
        newUser.setPassword(
                passwordEncoder.encode(user.getPassword()));

        newUser.setActive(true);

        return userRepository.save(newUser);
    }

    // Create Admin account through the separate admin setup process.
    @Transactional
    public User createAdmin(User user) {

        validateUserDetails(user);

        String email = user.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email already registered!");
        }

        User admin = new User();

        admin.setName(user.getName().trim());
        admin.setEmail(email);
        admin.setPhone(
                user.getPhone() == null
                        ? null
                        : user.getPhone().trim());

        admin.setRole("ADMIN");
        admin.setPassword(
                passwordEncoder.encode(user.getPassword()));

        admin.setActive(true);

        return userRepository.save(admin);
    }

    // Reset password for an existing Recruiter account.
    @Transactional
    public void resetRecruiterPassword(
            Long recruiterId,
            String newPassword) {

        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        int passwordBytes = newPassword
                .getBytes(StandardCharsets.UTF_8).length;

        if (passwordBytes > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 bytes.");
        }

        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recruiter account not found."));

        if (!"RECRUITER".equalsIgnoreCase(recruiter.getRole())) {
            throw new IllegalArgumentException(
                    "Password reset is allowed only for recruiter accounts.");
        }

        recruiter.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(recruiter);
    }

    // Common registration validation
    private void validateUserDetails(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "Invalid user details.");
        }

        if (user.getName() == null
                || user.getName().isBlank()
                || user.getName().trim().length() > 100) {

            throw new IllegalArgumentException(
                    "Please enter a valid name.");
        }

        if (user.getEmail() == null
                || user.getEmail().isBlank()
                || user.getEmail().trim().length() > 254
                || !user.getEmail().trim().matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new IllegalArgumentException(
                    "Please enter a valid email address.");
        }

        if (user.getPassword() == null
                || user.getPassword().length() < 8) {

            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        int passwordBytes = user.getPassword()
                .getBytes(StandardCharsets.UTF_8).length;

        if (passwordBytes > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 bytes.");
        }

        if (user.getRole() == null
                || user.getRole().isBlank()) {

            throw new IllegalArgumentException(
                    "Please select an account role.");
        }
    }
}
