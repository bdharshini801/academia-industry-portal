
package com.portal.academia.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mentor_evaluations")
public class MentorEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "application_id", nullable = false, unique = true)
    private InternshipApplication application;

    private String mentorName;

    private Integer technicalSkillsRating;

    private Integer communicationRating;

    private Integer teamworkRating;

    private Integer problemSolvingRating;

    private Integer punctualityRating;

    private Double overallRating;

    @Column(length = 2000)
    private String feedback;

    private LocalDateTime evaluatedAt;

    public MentorEvaluation() {
    }

    @PrePersist
    public void onEvaluate() {
        evaluatedAt = LocalDateTime.now();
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

    public String getMentorName() {
        return mentorName;
    }

    public void setMentorName(String mentorName) {
        this.mentorName = mentorName;
    }

    public Integer getTechnicalSkillsRating() {
        return technicalSkillsRating;
    }

    public void setTechnicalSkillsRating(Integer rating) {
        this.technicalSkillsRating = rating;
    }

    public Integer getCommunicationRating() {
        return communicationRating;
    }

    public void setCommunicationRating(Integer rating) {
        this.communicationRating = rating;
    }

    public Integer getTeamworkRating() {
        return teamworkRating;
    }

    public void setTeamworkRating(Integer rating) {
        this.teamworkRating = rating;
    }

    public Integer getProblemSolvingRating() {
        return problemSolvingRating;
    }

    public void setProblemSolvingRating(Integer rating) {
        this.problemSolvingRating = rating;
    }

    public Integer getPunctualityRating() {
        return punctualityRating;
    }

    public void setPunctualityRating(Integer rating) {
        this.punctualityRating = rating;
    }

    public Double getOverallRating() {
        return overallRating;
    }

    public void setOverallRating(Double overallRating) {
        this.overallRating = overallRating;
    }

    public String getFeedback() {
        return feedback;
    }

    public void setFeedback(String feedback) {
        this.feedback = feedback;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }
}
