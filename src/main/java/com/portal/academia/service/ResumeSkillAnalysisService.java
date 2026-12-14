
package com.portal.academia.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ResumeSkillAnalysisService {

    private final List<String> availableSkills = List.of(
            "Java",
            "Python",
            "HTML",
            "CSS",
            "JavaScript",
            "React",
            "Spring Boot",
            "SQL",
            "MySQL",
            "Node.js",
            "C",
            "C++",
            "PHP",
            "MongoDB",
            "Git",
            "REST API",
            "Data Structures",
            "Machine Learning",
            "Bootstrap",
            "Angular"
    );

    public List<String> detectSkills(String resumeText) {

        List<String> detectedSkills = new ArrayList<>();

        if (resumeText == null || resumeText.isBlank()) {
            return detectedSkills;
        }

        String text = resumeText.toLowerCase(Locale.ROOT);

        for (String skill : availableSkills) {

            String skillToFind = skill.toLowerCase(Locale.ROOT);

            if (text.matches(
                    "(?s).*\\b" + java.util.regex.Pattern.quote(skillToFind)
                            + "\\b.*")) {

                detectedSkills.add(skill);
            }
        }

        return detectedSkills;
    }
}
