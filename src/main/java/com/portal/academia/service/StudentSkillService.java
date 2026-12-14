
package com.portal.academia.service;

import com.portal.academia.entity.StudentSkill;
import com.portal.academia.entity.User;

import com.portal.academia.repository.StudentSkillRepository;
import com.portal.academia.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class StudentSkillService {

    private static final int MAX_SKILL_LENGTH = 100;

    private final StudentSkillRepository skillRepository;
    private final UserRepository userRepository;

    public StudentSkillService(
            StudentSkillRepository skillRepository,
            UserRepository userRepository) {

        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    // Validate student account
    private User validateStudent(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "Invalid user account!");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found!"));

        if (!"STUDENT".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only students can access student skills!");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalStateException(
                    "Your account is inactive. Please contact the administrator!");
        }

        return user;
    }

    // Validate skill name
    private String validateSkillName(String skillName) {

        if (skillName == null || skillName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter a skill!");
        }

        String cleanedSkill = skillName.trim();

        if (cleanedSkill.length() > MAX_SKILL_LENGTH) {
            throw new IllegalArgumentException(
                    "Skill name must not exceed 100 characters!");
        }

        if (cleanedSkill.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(
                    "Skill name contains invalid characters!");
        }

        return cleanedSkill;
    }

    // Add a new student skill
    public StudentSkill addSkill(Long userId, String skillName) {

        User user = validateStudent(userId);

        String cleanedSkill = validateSkillName(skillName);

        List<StudentSkill> existingSkills =
                skillRepository.findByUser(user);

        boolean alreadyExists = existingSkills.stream()
                .anyMatch(skill ->
                        skill.getSkillName() != null &&
                        skill.getSkillName()
                                .equalsIgnoreCase(cleanedSkill));

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "This skill already exists!");
        }

        StudentSkill skill = new StudentSkill();

        skill.setUser(user);
        skill.setSkillName(cleanedSkill);

        return skillRepository.save(skill);
    }

    // Get skills belonging to the logged-in student
    public List<StudentSkill> getSkills(Long userId) {

        User user = validateStudent(userId);

        return skillRepository.findByUser(user);
    }

    // Delete only the logged-in student's own skill
    public void deleteSkill(Long userId, Long skillId) {

        User user = validateStudent(userId);

        if (skillId == null) {
            throw new IllegalArgumentException(
                    "Invalid skill ID!");
        }

        StudentSkill skill = skillRepository.findById(skillId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Skill not found!"));

        if (skill.getUser() == null ||
                !Objects.equals(
                        skill.getUser().getId(),
                        user.getId())) {

            throw new IllegalArgumentException(
                    "You cannot delete another student's skill!");
        }

        skillRepository.delete(skill);
    }
}
