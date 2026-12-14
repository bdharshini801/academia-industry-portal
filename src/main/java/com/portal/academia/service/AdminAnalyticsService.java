
package com.portal.academia.service;

import com.portal.academia.entity.Internship;
import com.portal.academia.entity.StudentProfile;
import com.portal.academia.entity.PPORecord;
import com.portal.academia.entity.InternshipApplication;

import com.portal.academia.repository.StudentProfileRepository;
import com.portal.academia.repository.InternshipRepository;
import com.portal.academia.repository.InternshipApplicationRepository;
import com.portal.academia.repository.PPORecordRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminAnalyticsService {

    private final StudentProfileRepository studentProfileRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipApplicationRepository applicationRepository;
    private final PPORecordRepository ppoRecordRepository;

    public AdminAnalyticsService(
            StudentProfileRepository studentProfileRepository,
            InternshipRepository internshipRepository,
            InternshipApplicationRepository applicationRepository,
            PPORecordRepository ppoRecordRepository) {

        this.studentProfileRepository = studentProfileRepository;
        this.internshipRepository = internshipRepository;
        this.applicationRepository = applicationRepository;
        this.ppoRecordRepository = ppoRecordRepository;
    }

    // 1. Department-wise placement rates
    public List<Map<String, Object>> getDepartmentPlacementRates() {

        List<StudentProfile> profiles =
                studentProfileRepository.findAll();

        // Load applications once instead of querying for every student.
        List<InternshipApplication> applications =
                applicationRepository.findAll();

        Set<Long> placedStudentIds = new HashSet<>();

        for (InternshipApplication application : applications) {

            if (application.getStudent() != null
                    && application.getStudent().getId() != null
                    && "ACCEPTED".equalsIgnoreCase(
                            application.getStatus())) {

                placedStudentIds.add(
                        application.getStudent().getId());
            }
        }

        Map<String, List<StudentProfile>> departments =
                profiles.stream()
                        .filter(profile ->
                                profile.getDepartment() != null
                                && !profile.getDepartment().isBlank())
                        .filter(profile ->
                                profile.getUser() != null
                                && profile.getUser().getId() != null)
                        .collect(Collectors.groupingBy(
                                profile -> profile.getDepartment().trim()));

        List<Map<String, Object>> result = new ArrayList<>();

        for (Map.Entry<String, List<StudentProfile>> entry
                : departments.entrySet()) {

            List<StudentProfile> departmentStudents = entry.getValue();

            long totalStudents = departmentStudents.size();

            long placedStudents = departmentStudents.stream()
                    .filter(profile ->
                            placedStudentIds.contains(
                                    profile.getUser().getId()))
                    .count();

            double placementRate = totalStudents == 0
                    ? 0
                    : (placedStudents * 100.0) / totalStudents;

            Map<String, Object> row = new LinkedHashMap<>();

            row.put("department", entry.getKey());
            row.put("totalStudents", totalStudents);
            row.put("placedStudents", placedStudents);
            row.put("placementRate",
                    Math.round(placementRate * 100.0) / 100.0);

            result.add(row);
        }

        result.sort((a, b) ->
                Double.compare(
                        ((Number) b.get("placementRate")).doubleValue(),
                        ((Number) a.get("placementRate")).doubleValue()));

        return result;
    }

    // 2. Top recruiting companies
    public List<Map<String, Object>> getTopRecruitingCompanies() {

        List<Internship> internships =
                internshipRepository.findAll();

        // Load all applications once.
        List<InternshipApplication> applications =
                applicationRepository.findAll();

        Map<Long, Long> acceptedByInternship = new HashMap<>();

        for (InternshipApplication application : applications) {

            if (application.getInternship() != null
                    && application.getInternship().getId() != null
                    && "ACCEPTED".equalsIgnoreCase(
                            application.getStatus())) {

                Long internshipId =
                        application.getInternship().getId();

                acceptedByInternship.merge(
                        internshipId, 1L, Long::sum);
            }
        }

        Map<String, Long> companyCounts = new HashMap<>();

        for (Internship internship : internships) {

            if (internship.getId() == null
                    || internship.getCompanyName() == null
                    || internship.getCompanyName().isBlank()) {
                continue;
            }

            long acceptedApplications =
                    acceptedByInternship.getOrDefault(
                            internship.getId(), 0L);

            companyCounts.merge(
                    internship.getCompanyName().trim(),
                    acceptedApplications,
                    Long::sum);
        }

        return companyCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue()
                        .reversed())
                .limit(10)
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("company", entry.getKey());
                    row.put("acceptedApplications", entry.getValue());

                    return row;
                })
                .collect(Collectors.toList());
    }

    // 3. In-demand skill trends
    public List<Map<String, Object>> getInDemandSkills() {

        List<Internship> internships =
                internshipRepository.findAll();

        Map<String, Long> skillCounts = new TreeMap<>(
                String.CASE_INSENSITIVE_ORDER);

        for (Internship internship : internships) {

            String requiredSkills =
                    internship.getRequiredSkills();

            if (requiredSkills == null || requiredSkills.isBlank()) {
                continue;
            }

            String[] skills = requiredSkills.split("[,;]");

            for (String skill : skills) {

                String cleanedSkill = skill.trim();

                if (!cleanedSkill.isEmpty()) {
                    skillCounts.merge(
                            cleanedSkill,
                            1L,
                            Long::sum);
                }
            }
        }

        return skillCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue()
                        .reversed())
                .limit(10)
                .map(entry -> {
                    Map<String, Object> row = new LinkedHashMap<>();

                    row.put("skill", entry.getKey());
                    row.put("demandCount", entry.getValue());

                    return row;
                })
                .collect(Collectors.toList());
    }

    // 4. Overall PPO statistics
    public Map<String, Object> getPPOStatistics() {

        List<PPORecord> records =
                ppoRecordRepository.findAll();

        long totalOffers = records.size();

        long acceptedOffers = records.stream()
                .filter(ppo -> "ACCEPTED".equalsIgnoreCase(
                        ppo.getStudentDecision()))
                .count();

        long declinedOffers = records.stream()
                .filter(ppo -> "DECLINED".equalsIgnoreCase(
                        ppo.getStudentDecision()))
                .count();

        // Include null decisions as unanswered offers.
        long pendingOffers = records.stream()
                .filter(ppo ->
                        ppo.getStudentDecision() == null
                        || "NOT_RESPONDED".equalsIgnoreCase(
                                ppo.getStudentDecision()))
                .count();

        long joinedStudents = records.stream()
                .filter(ppo -> "JOINED".equalsIgnoreCase(
                        ppo.getConversionStatus()))
                .count();

        double conversionRate = totalOffers == 0
                ? 0
                : (joinedStudents * 100.0) / totalOffers;

        Map<String, Object> statistics = new LinkedHashMap<>();

        statistics.put("totalOffers", totalOffers);
        statistics.put("acceptedOffers", acceptedOffers);
        statistics.put("declinedOffers", declinedOffers);
        statistics.put("pendingOffers", pendingOffers);
        statistics.put("joinedStudents", joinedStudents);
        statistics.put("conversionRate",
                Math.round(conversionRate * 100.0) / 100.0);

        return statistics;
    }

    // 5. Company-wise PPO conversion statistics
    public List<Map<String, Object>> getCompanyWisePPOStatistics() {

        List<PPORecord> records =
                ppoRecordRepository.findAll();

        Map<String, List<PPORecord>> companyRecords =
                records.stream()
                        .filter(ppo ->
                                ppo.getApplication() != null
                                && ppo.getApplication().getInternship() != null
                                && ppo.getApplication().getInternship()
                                        .getCompanyName() != null
                                && !ppo.getApplication().getInternship()
                                        .getCompanyName().isBlank())
                        .collect(Collectors.groupingBy(
                                ppo -> ppo.getApplication()
                                        .getInternship()
                                        .getCompanyName().trim()));

        List<Map<String, Object>> result = new ArrayList<>();

        for (Map.Entry<String, List<PPORecord>> entry
                : companyRecords.entrySet()) {

            List<PPORecord> companyPPOs = entry.getValue();

            long totalOffers = companyPPOs.size();

            long acceptedOffers = companyPPOs.stream()
                    .filter(ppo -> "ACCEPTED".equalsIgnoreCase(
                            ppo.getStudentDecision()))
                    .count();

            long joinedStudents = companyPPOs.stream()
                    .filter(ppo -> "JOINED".equalsIgnoreCase(
                            ppo.getConversionStatus()))
                    .count();

            double conversionRate = totalOffers == 0
                    ? 0
                    : (joinedStudents * 100.0) / totalOffers;

            Map<String, Object> row = new LinkedHashMap<>();

            row.put("company", entry.getKey());
            row.put("totalOffers", totalOffers);
            row.put("acceptedOffers", acceptedOffers);
            row.put("joinedStudents", joinedStudents);
            row.put("conversionRate",
                    Math.round(conversionRate * 100.0) / 100.0);

            result.add(row);
        }

        result.sort((a, b) ->
                Long.compare(
                        ((Number) b.get("joinedStudents")).longValue(),
                        ((Number) a.get("joinedStudents")).longValue()));

        return result;
    }
}
