package com.ats.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "ats_reports", indexes = {
    @Index(name = "idx_ats_report_resume", columnList = "resume_id"),
    @Index(name = "idx_ats_report_jd", columnList = "job_description_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AtsReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_description_id", nullable = false)
    private JobDescription jobDescription;

    @Column(name = "ats_score", nullable = false)
    private Double atsScore;

    @Column(name = "skills_match")
    private Double skillsMatch;

    @Column(name = "experience_match")
    private Double experienceMatch;

    @Column(name = "projects_match")
    private Double projectsMatch;

    @Column(name = "education_match")
    private Double educationMatch;

    @Column(name = "keywords_match")
    private Double keywordsMatch;

    @Column(name = "formatting_match")
    private Double formattingMatch;

    @Column(name = "missing_skills", columnDefinition = "TEXT")
    private String missingSkills;

    @Column(name = "recommendations", columnDefinition = "TEXT")
    private String recommendations;

    @Column(name = "matching_percentage")
    private Integer matchingPercentage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
