
package com.portal.academia.service;

import com.portal.academia.entity.StudentProfile;
import com.portal.academia.entity.User;
import com.portal.academia.repository.StudentProfileRepository;
import com.portal.academia.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE =
            5 * 1024 * 1024;

    private static final String UPLOAD_FOLDER =
            "uploads/resumes";

    private static final String PDF_FILENAME_PATTERN =
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.pdf$";

    private final UserRepository userRepository;
    private final StudentProfileRepository profileRepository;
    private final ResumeAnalysisService resumeAnalysisService;
    private final ResumeSkillAnalysisService resumeSkillAnalysisService;

    public ResumeService(
            UserRepository userRepository,
            StudentProfileRepository profileRepository,
            ResumeAnalysisService resumeAnalysisService,
            ResumeSkillAnalysisService resumeSkillAnalysisService) {

        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.resumeAnalysisService = resumeAnalysisService;
        this.resumeSkillAnalysisService = resumeSkillAnalysisService;
    }

    // Validate student account before performing resume operations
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
                    "Only students can access resumes!");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalStateException(
                    "Your account is inactive. Please contact the administrator!");
        }

        return user;
    }

    // Get the private resume storage directory
    private Path getUploadDirectory() {

        return Paths.get(UPLOAD_FOLDER)
                .toAbsolutePath()
                .normalize();
    }

    // Upload student resume
    public void uploadResume(Long userId, MultipartFile file) {

        User user = validateStudent(userId);

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a PDF file!");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB!");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null ||
                !originalFilename.toLowerCase(Locale.ROOT).endsWith(".pdf")) {

            throw new IllegalArgumentException(
                    "Only PDF files are allowed!");
        }

        try {
            // Read uploaded file once
            byte[] fileBytes = file.getBytes();

            if (fileBytes.length == 0 ||
                    fileBytes.length > MAX_FILE_SIZE) {

                throw new IllegalArgumentException(
                        "Invalid file size!");
            }

            // Verify PDF signature
            if (fileBytes.length < 5 ||
                    !new String(
                            fileBytes, 0, 5,
                            java.nio.charset.StandardCharsets.US_ASCII
                    ).equals("%PDF-")) {

                throw new IllegalArgumentException(
                        "Invalid PDF file!");
            }

            // Parse the PDF before saving it.
            // This also applies the page and extracted-text limits
            // implemented in ResumeAnalysisService.
            resumeAnalysisService.extractText(fileBytes);

            // Generate a random filename instead of trusting
            // the original uploaded filename.
            String filename = UUID.randomUUID() + ".pdf";

            Path uploadDirectory = getUploadDirectory();

            Files.createDirectories(uploadDirectory);

            Path destination = uploadDirectory
                    .resolve(filename)
                    .normalize();

            if (!destination.startsWith(uploadDirectory)) {
                throw new IllegalArgumentException(
                        "Invalid file path!");
            }

            // CREATE_NEW prevents accidentally overwriting a file.
            Files.write(
                    destination,
                    fileBytes,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE
            );

            try {
                StudentProfile profile =
                        profileRepository.findByUser(user)
                                .orElseGet(() -> {
                                    StudentProfile newProfile =
                                            new StudentProfile();

                                    newProfile.setUser(user);

                                    return newProfile;
                                });

                profile.setResumeFileName(filename);

                profileRepository.save(profile);

            } catch (RuntimeException e) {

                // Remove the newly uploaded file if saving
                // the profile fails.
                Files.deleteIfExists(destination);

                throw e;
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to upload or validate resume!", e);
        }
    }

    // Extract text from the student's saved resume
    public String analyzeResume(Long userId) {

        User user = validateStudent(userId);

        StudentProfile profile = profileRepository.findByUser(user)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Please complete your profile first!"));

        String filename = profile.getResumeFileName();

        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException(
                    "Please upload your resume first!");
        }

        // Only accept filenames generated by this service.
        if (!filename.matches(PDF_FILENAME_PATTERN)) {
            throw new IllegalArgumentException(
                    "Invalid stored resume filename!");
        }

        try {
            Path uploadDirectory = getUploadDirectory();

            Path resumePath = uploadDirectory
                    .resolve(filename)
                    .normalize();

            if (!resumePath.startsWith(uploadDirectory) ||
                    !Files.isRegularFile(
                            resumePath,
                            LinkOption.NOFOLLOW_LINKS)) {

                throw new IllegalArgumentException(
                        "Resume file not found!");
            }

            long fileSize = Files.size(resumePath);

            if (fileSize <= 0 || fileSize > MAX_FILE_SIZE) {
                throw new IllegalArgumentException(
                        "Stored resume has an invalid file size!");
            }

            byte[] resumeBytes = Files.readAllBytes(resumePath);

            return resumeAnalysisService.extractText(resumeBytes);

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to read resume!", e);
        }
    }

    // Existing skill detection - preserved
    public List<String> analyzeResumeSkills(Long userId) {

        String resumeText = analyzeResume(userId);

        return resumeSkillAnalysisService.detectSkills(resumeText);
    }

    // Existing complete resume parsing - preserved
    public ResumeAnalysisService.ResumeData analyzeCompleteResume(
            Long userId) {

        String resumeText = analyzeResume(userId);

        return resumeAnalysisService.parseResume(resumeText);
    }
}
