package com.ats.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "education", indexes = {
    @Index(name = "idx_education_resume", columnList = "resume_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Education {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String degree;

    @Column(nullable = false)
    private String college;

    @Column(name = "graduation_year")
    private Integer graduationYear;

    private String specialization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;
}
