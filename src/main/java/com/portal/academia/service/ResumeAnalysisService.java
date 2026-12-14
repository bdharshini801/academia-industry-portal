
package com.portal.academia.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

@Service
public class ResumeAnalysisService {

    private static final int MAX_PDF_SIZE =
            5 * 1024 * 1024;

    private static final int MAX_PDF_PAGES = 30;

    private static final int MAX_EXTRACTED_TEXT_LENGTH =
            200_000;

    private static final List<String> SKILL_LIST = List.of(
            "Java", "Python", "C", "C++", "JavaScript",
            "HTML", "CSS", "Bootstrap", "React", "Angular",
            "Node.js", "Express.js", "Spring Boot",
            "MySQL", "SQL", "MongoDB", "PostgreSQL",
            "Data Structures", "Algorithms", "OOP",
            "Git", "GitHub", "REST API", "Docker",
            "AWS", "Azure", "Machine Learning",
            "Artificial Intelligence", "Power BI",
            "Excel", "PHP", "TypeScript", "Tailwind CSS"
    );

    private static final Pattern URL_PATTERN = Pattern.compile(
            "(?i)\\b(?:https?://|www\\.)[^\\s<>]+"
    );

    // Extract text from PDF safely
    public String extractText(byte[] pdfBytes) throws IOException {

        if (pdfBytes == null || pdfBytes.length == 0) {
            throw new IllegalArgumentException(
                    "Please upload a resume."
            );
        }

        if (pdfBytes.length > MAX_PDF_SIZE) {
            throw new IllegalArgumentException(
                    "Resume PDF must not exceed 5 MB."
            );
        }

        try (PDDocument document = Loader.loadPDF(pdfBytes)) {

            // Check PDF page count
            if (document.getNumberOfPages() == 0) {
                throw new IllegalArgumentException(
                        "PDF contains no pages."
                );
            }

            if (document.getNumberOfPages() > MAX_PDF_PAGES) {
                throw new IllegalArgumentException(
                        "Resume PDF must not contain more than 30 pages."
                );
            }

            PDFTextStripper pdfStripper =
                    new PDFTextStripper();

            String extractedText =
                    pdfStripper.getText(document);

            if (extractedText == null ||
                    extractedText.isBlank()) {

                throw new IllegalArgumentException(
                        "No readable text found in the PDF resume."
                );
            }

            if (extractedText.length() >
                    MAX_EXTRACTED_TEXT_LENGTH) {

                throw new IllegalArgumentException(
                        "Resume contains too much text to analyze."
                );
            }

            return extractedText;

        } catch (IOException e) {

            throw new IOException(
                    "Invalid, damaged, encrypted or unreadable PDF file.",
                    e
            );
        }
    }

    // Main resume parsing method
    public ResumeData parseResume(String extractedText) {

        if (extractedText == null ||
                extractedText.isBlank()) {

            throw new IllegalArgumentException(
                    "Resume text cannot be empty."
            );
        }

        if (extractedText.length() >
                MAX_EXTRACTED_TEXT_LENGTH) {

            throw new IllegalArgumentException(
                    "Resume text exceeds the allowed size."
            );
        }

        ResumeData data = new ResumeData();

        data.setExtractedText(extractedText);

        data.setSkills(
                extractSkills(extractedText)
        );

        data.setEducation(
                extractSection(extractedText, "education")
        );

        data.setProjects(
                extractSection(extractedText, "projects")
        );

        data.setCertifications(
                extractSection(extractedText, "certifications")
        );

        data.setExperience(
                extractSection(extractedText, "experience")
        );

        data.setLinks(
                extractLinks(extractedText)
        );

        return data;
    }

    // Extract skills from resume
    private List<String> extractSkills(String text) {

        Set<String> foundSkills = new LinkedHashSet<>();

        String lowerText = text.toLowerCase();

        for (String skill : SKILL_LIST) {

            Pattern pattern = Pattern.compile(
                    "(?i)(?<![a-z0-9])"
                    + Pattern.quote(skill)
                    + "(?![a-z0-9])"
            );

            if (pattern.matcher(lowerText).find()) {
                foundSkills.add(skill);
            }
        }

        return new ArrayList<>(foundSkills);
    }

    // Extract information under a particular heading
    private List<String> extractSection(
            String text,
            String requestedSection) {

        List<String> result = new ArrayList<>();

        String currentSection = "";

        String[] lines = text.split("\\R");

        for (String originalLine : lines) {

            String line = originalLine.trim();

            if (line.isEmpty()) {
                continue;
            }

            String detectedSection =
                    identifySection(line);

            if (!detectedSection.isEmpty()) {
                currentSection = detectedSection;
                continue;
            }

            if (currentSection.equals(requestedSection)) {

                line = line.replaceAll(
                        "^[•*\\-\\d.]+\\s*",
                        ""
                ).trim();

                if (!line.isEmpty()) {
                    result.add(line);
                }
            }
        }

        return result;
    }

    // Identify common resume section headings
    private String identifySection(String line) {

        String heading = line.toLowerCase()
                .replaceAll("[^a-z ]", "")
                .trim();

        if (heading.matches(
                "education|academic qualification|academic qualifications|educational qualification")) {
            return "education";
        }

        if (heading.matches(
                "projects|project|personal projects|academic projects|technical projects")) {
            return "projects";
        }

        if (heading.matches(
                "certifications|certificates|certification")) {
            return "certifications";
        }

        if (heading.matches(
                "experience|work experience|professional experience|internship|internships")) {
            return "experience";
        }

        if (heading.matches(
                "skills|technical skills|key skills|core skills|technical expertise")) {
            return "skills";
        }

        return "";
    }

    // Extract GitHub, LinkedIn, portfolio and other URLs
    private List<String> extractLinks(String text) {

        Set<String> links = new LinkedHashSet<>();

        Matcher matcher = URL_PATTERN.matcher(text);

        while (matcher.find()) {

            String link = matcher.group();

            link = link.replaceAll("[),.;]+$", "");

            links.add(link);
        }

        return new ArrayList<>(links);
    }

    // Data returned by the resume parser
    public static class ResumeData {

        private String extractedText;

        private List<String> skills = new ArrayList<>();

        private List<String> education = new ArrayList<>();

        private List<String> projects = new ArrayList<>();

        private List<String> certifications = new ArrayList<>();

        private List<String> experience = new ArrayList<>();

        private List<String> links = new ArrayList<>();

        public String getExtractedText() {
            return extractedText;
        }

        public void setExtractedText(String extractedText) {
            this.extractedText = extractedText;
        }

        public List<String> getSkills() {
            return skills;
        }

        public void setSkills(List<String> skills) {
            this.skills = skills;
        }

        public List<String> getEducation() {
            return education;
        }

        public void setEducation(List<String> education) {
            this.education = education;
        }

        public List<String> getProjects() {
            return projects;
        }

        public void setProjects(List<String> projects) {
            this.projects = projects;
        }

        public List<String> getCertifications() {
            return certifications;
        }

        public void setCertifications(List<String> certifications) {
            this.certifications = certifications;
        }

        public List<String> getExperience() {
            return experience;
        }

        public void setExperience(List<String> experience) {
            this.experience = experience;
        }

        public List<String> getLinks() {
            return links;
        }

        public void setLinks(List<String> links) {
            this.links = links;
        }
    }
}
