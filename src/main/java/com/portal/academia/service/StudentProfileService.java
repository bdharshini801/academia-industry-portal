
package com.portal.academia.service;

import com.portal.academia.entity.StudentProfile;
import com.portal.academia.entity.User;

import com.portal.academia.repository.StudentProfileRepository;
import com.portal.academia.repository.UserRepository;

import org.springframework.stereotype.Service;

@Service
public class StudentProfileService {

    private final StudentProfileRepository profileRepository;
    private final UserRepository userRepository;

    public StudentProfileService(
            StudentProfileRepository profileRepository,
            UserRepository userRepository) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public StudentProfile saveProfile(
            Long userId,
            String college,
            String department,
            Integer graduationYear) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found!"));

        if (!"STUDENT".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only students can create profiles!");
        }

        StudentProfile profile = profileRepository
                .findByUser(user)
                .orElse(new StudentProfile());

        profile.setUser(user);
        profile.setCollege(college);
        profile.setDepartment(department);
        profile.setGraduationYear(graduationYear);

        return profileRepository.save(profile);
    }

    public StudentProfile getProfile(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found!"));

        return profileRepository.findByUser(user)
                .orElse(null);
    }
}
