package com.ats.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectDTO {

    private Long id;
    private String projectName;
    private String description;
    private String technologies;
    private String projectLink;
}
