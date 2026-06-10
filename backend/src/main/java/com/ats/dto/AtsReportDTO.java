package com.ats.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AtsReportDTO {

    private Long id;
    private Long resumeId;
    private Long jobDescriptionId;
    private Double atsScore;
    private Double skillsMatch;
    private Double experienceMatch;
    private Double projectsMatch;
    private Double educationMatch;
    private Double keywordsMatch;
    private Double formattingMatch;
    private String missingSkills;
    private String recommendations;
    private Integer matchingPercentage;
    private LocalDateTime createdAt;
    
    // Helper methods
    public String getScoreCategory() {
        if (atsScore >= 90) {
            return "Excellent";
        } else if (atsScore >= 75) {
            return "Good";
        } else if (atsScore >= 50) {
            return "Average";
        } else {
            return "Needs Improvement";
        }
    }
}
