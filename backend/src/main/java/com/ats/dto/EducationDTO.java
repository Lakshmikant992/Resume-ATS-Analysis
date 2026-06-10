package com.ats.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EducationDTO {

    private Long id;
    private String degree;
    private String college;
    private Integer graduationYear;
    private String specialization;
}
