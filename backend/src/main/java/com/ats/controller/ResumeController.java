package com.ats.controller;

import com.ats.dto.ResumeDTO;
import com.ats.entity.Resume;
import com.ats.service.ResumeParserService;
import com.ats.repository.ResumeRepository;
import com.ats.entity.Skill;
import com.ats.entity.Education;
import com.ats.entity.Experience;
import com.ats.entity.Project;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/resume")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@Slf4j
public class ResumeController {

    @Autowired
    private ResumeParserService resumeParserService;

    @Autowired
    private ResumeRepository resumeRepository;

    /**
     * Upload and parse resume
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(@RequestParam("file") MultipartFile file) {
        try {
            log.info("Uploading resume: {}", file.getOriginalFilename());

            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "File is empty"));
            }

            String filename = file.getOriginalFilename();
            if (!filename.toLowerCase().matches(".*\\.(pdf|docx)$")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Only PDF and DOCX files are supported"));
            }

            // Extract text
            String extractedText;
            if (filename.toLowerCase().endsWith(".pdf")) {
                extractedText = resumeParserService.extractTextFromPdf(file);
            } else {
                extractedText = resumeParserService.extractTextFromDocx(file);
            }

            // Save resume
            Resume savedResume = resumeParserService.saveResume(file, extractedText);

            return ResponseEntity.ok(Map.of(
                    "message", "Resume uploaded successfully",
                    "resumeId", savedResume.getId(),
                    "name", savedResume.getName(),
                    "email", savedResume.getEmail(),
                    "phone", savedResume.getPhone()
            ));

        } catch (IOException e) {
            log.error("Error uploading resume", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload resume: " + e.getMessage()));
        }
    }

    /**
     * Get resume by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getResume(@PathVariable Long id) {
        try {
            Resume resume = resumeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Resume not found"));

            ResumeDTO dto = ResumeDTO.builder()
                    .id(resume.getId())
                    .name(resume.getName())
                    .email(resume.getEmail())
                    .phone(resume.getPhone())
                    .fileName(resume.getFileName())
                    .atsScore(resume.getAtsScore())
                    .uploadedAt(resume.getUploadedAt())
                    .updatedAt(resume.getUpdatedAt())
                    .skills(resume.getSkills().stream()
                            .map(s -> new com.ats.dto.SkillDTO(s.getId(), s.getSkillName(), s.getProficiencyLevel()))
                            .collect(Collectors.toList()))
                    .education(resume.getEducation().stream()
                            .map(e -> new com.ats.dto.EducationDTO(e.getId(), e.getDegree(), e.getCollege(), 
                                                                  e.getGraduationYear(), e.getSpecialization()))
                            .collect(Collectors.toList()))
                    .experience(resume.getExperience().stream()
                            .map(ex -> new com.ats.dto.ExperienceDTO(ex.getId(), ex.getCompany(), ex.getRole(),
                                                                    ex.getStartDate(), ex.getEndDate(), 
                                                                    ex.getIsCurrentlyWorking(), ex.getDescription()))
                            .collect(Collectors.toList()))
                    .projects(resume.getProjects().stream()
                            .map(p -> new com.ats.dto.ProjectDTO(p.getId(), p.getProjectName(), p.getDescription(),
                                                                p.getTechnologies(), p.getProjectLink()))
                            .collect(Collectors.toList()))
                    .build();

            return ResponseEntity.ok(dto);

        } catch (Exception e) {
            log.error("Error retrieving resume", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Resume not found"));
        }
    }

    /**
     * Delete resume
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResume(@PathVariable Long id) {
        try {
            if (!resumeRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Resume not found"));
            }

            resumeRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Resume deleted successfully"));

        } catch (Exception e) {
            log.error("Error deleting resume", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete resume"));
        }
    }
}
