
package com.portal.academia.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "internship_performance")
public class InternshipPerformance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(
        name = "application_id",
        nullable = false,
        unique = true
    )
    private InternshipApplication application;

    private Double attendancePercentage;

    private Integer totalTasks;

    private Integer completedTasks;

    private Double projectCompletionPercentage;

    private Double performanceScore;

    @Column(length = 2000)
    private String performanceRemarks;

    private LocalDateTime evaluatedAt;

    public InternshipPerformance() {}

    @PrePersist
    public void onCreate() {
        evaluatedAt = LocalDateTime.now();
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public InternshipApplication getApplication() {
        return application;
    }

    public void setApplication(InternshipApplication application) {
        this.application = application;
    }

    public Double getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(Double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    public Integer getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(Integer totalTasks) {
        this.totalTasks = totalTasks;
    }

    public Integer getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(Integer completedTasks) {
        this.completedTasks = completedTasks;
    }

    public Double getProjectCompletionPercentage() {
        return projectCompletionPercentage;
    }

    public void setProjectCompletionPercentage(Double projectCompletionPercentage) {
        this.projectCompletionPercentage = projectCompletionPercentage;
    }

    public Double getPerformanceScore() {
        return performanceScore;
    }

    public void setPerformanceScore(Double performanceScore) {
        this.performanceScore = performanceScore;
    }

    public String getPerformanceRemarks() {
        return performanceRemarks;
    }

    public void setPerformanceRemarks(String performanceRemarks) {
        this.performanceRemarks = performanceRemarks;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }
}
