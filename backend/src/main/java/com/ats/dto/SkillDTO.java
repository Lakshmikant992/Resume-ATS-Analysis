package com.ats.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillDTO {

    private Long id;
    private String skillName;
    private String proficiencyLevel;
}
