package com.ats.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeDTO {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String fileName;
    private Double atsScore;
    private LocalDateTime uploadedAt;
    private LocalDateTime updatedAt;
    
    private List<SkillDTO> skills;
    private List<EducationDTO> education;
    private List<ExperienceDTO> experience;
    private List<ProjectDTO> projects;
}
