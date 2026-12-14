
package com.portal.academia.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ppo_records")
public class PPORecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private InternshipApplication application;

    // PPO evaluation status
    private String status = "PENDING";

    // Full-time offer details
    private String jobRole;

    private String employmentType;

    private Double annualPackage;

    private LocalDate offerDate;

    private LocalDate joiningDate;

    // Student decision
    private String studentDecision = "NOT_RESPONDED";

    // Final conversion status
    private String conversionStatus = "NOT_CONVERTED";

    @Column(length = 2000)
    private String recruiterRemarks;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public PPORecord() {
    }

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public InternshipApplication getApplication() {
        return application;
    }

    public void setApplication(InternshipApplication application) {
        this.application = application;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    public String getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(String employmentType) {
        this.employmentType = employmentType;
    }

    public Double getAnnualPackage() {
        return annualPackage;
    }

    public void setAnnualPackage(Double annualPackage) {
        this.annualPackage = annualPackage;
    }

    public LocalDate getOfferDate() {
        return offerDate;
    }

    public void setOfferDate(LocalDate offerDate) {
        this.offerDate = offerDate;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public String getStudentDecision() {
        return studentDecision;
    }

    public void setStudentDecision(String studentDecision) {
        this.studentDecision = studentDecision;
    }

    public String getConversionStatus() {
        return conversionStatus;
    }

    public void setConversionStatus(String conversionStatus) {
        this.conversionStatus = conversionStatus;
    }

    public String getRecruiterRemarks() {
        return recruiterRemarks;
    }

    public void setRecruiterRemarks(String recruiterRemarks) {
        this.recruiterRemarks = recruiterRemarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

