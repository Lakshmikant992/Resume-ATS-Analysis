package com.ats.controller;

import com.ats.dto.AtsReportDTO;
import com.ats.entity.*;
import com.ats.repository.*;
import com.ats.service.AtsScoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/ats")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@Slf4j
public class AtsController {

    @Autowired
    private AtsScoreService atsScoreService;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private JobDescriptionRepository jobDescriptionRepository;

    @Autowired
    private AtsReportRepository atsReportRepository;

    /**
     * Analyze resume against job description
     */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeResume(
            @RequestParam Long resumeId,
            @RequestParam Long jobDescriptionId) {
        try {
            Resume resume = resumeRepository.findById(resumeId)
                    .orElseThrow(() -> new RuntimeException("Resume not found"));

            JobDescription jobDescription = jobDescriptionRepository.findById(jobDescriptionId)
                    .orElseThrow(() -> new RuntimeException("Job description not found"));

            // Check if report already exists
            Optional<AtsReport> existingReport = atsReportRepository
                    .findByResumeIdAndJobDescriptionId(resumeId, jobDescriptionId);

            if (existingReport.isPresent()) {
                return ResponseEntity.ok(mapToDTO(existingReport.get()));
            }

            // Calculate ATS scores
            Double skillsMatch = atsScoreService.calculateSkillsMatch(resume, jobDescription);
            Double experienceMatch = atsScoreService.calculateExperienceMatch(resume, jobDescription);
            Double projectsMatch = atsScoreService.calculateProjectsMatch(resume, jobDescription);
            Double educationMatch = atsScoreService.calculateEducationMatch(resume, jobDescription);
            Double keywordsMatch = atsScoreService.calculateKeywordsMatch(resume, jobDescription);
            Double formattingScore = atsScoreService.calculateFormattingScore(resume);

            Double atsScore = atsScoreService.calculateAtsScore(resume, jobDescription);

            // Get missing skills
            List<String> missingSkills = atsScoreService.detectMissingSkills(resume, jobDescription);

            // Create report
            AtsReport report = AtsReport.builder()
                    .resume(resume)
                    .jobDescription(jobDescription)
                    .atsScore(atsScore)
                    .skillsMatch(skillsMatch)
                    .experienceMatch(experienceMatch)
                    .projectsMatch(projectsMatch)
                    .educationMatch(educationMatch)
                    .keywordsMatch(keywordsMatch)
                    .formattingMatch(formattingScore)
                    .missingSkills(String.join(", ", missingSkills))
                    .matchingPercentage((int) atsScore)
                    .build();

            // Generate recommendations
            List<String> recommendations = atsScoreService.generateRecommendations(resume, jobDescription, report);
            report.setRecommendations(String.join("\n", recommendations));

            AtsReport savedReport = atsReportRepository.save(report);

            // Update resume ATS score
            resume.setAtsScore(atsScore);
            resumeRepository.save(resume);

            log.info("ATS Analysis completed - Resume ID: {}, ATS Score: {}", resumeId, atsScore);

            return ResponseEntity.ok(mapToDTO(savedReport));

        } catch (Exception e) {
            log.error("Error analyzing resume", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Analysis failed: " + e.getMessage()));
        }
    }

    /**
     * Get ATS report
     */
    @GetMapping("/report/{id}")
    public ResponseEntity<?> getReport(@PathVariable Long id) {
        try {
            AtsReport report = atsReportRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Report not found"));

            return ResponseEntity.ok(mapToDTO(report));

        } catch (Exception e) {
            log.error("Error retrieving report", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Report not found"));
        }
    }

    /**
     * Get all reports for a resume
     */
    @GetMapping("/reports/resume/{resumeId}")
    public ResponseEntity<?> getResumeReports(@PathVariable Long resumeId) {
        try {
            List<AtsReport> reports = atsReportRepository.findByResumeId(resumeId);
            List<AtsReportDTO> dtos = reports.stream()
                    .map(this::mapToDTO)
                    .toList();

            return ResponseEntity.ok(dtos);

        } catch (Exception e) {
            log.error("Error retrieving reports", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to retrieve reports"));
        }
    }

    private AtsReportDTO mapToDTO(AtsReport report) {
        return AtsReportDTO.builder()
                .id(report.getId())
                .resumeId(report.getResume().getId())
                .jobDescriptionId(report.getJobDescription().getId())
                .atsScore(report.getAtsScore())
                .skillsMatch(report.getSkillsMatch())
                .experienceMatch(report.getExperienceMatch())
                .projectsMatch(report.getProjectsMatch())
                .educationMatch(report.getEducationMatch())
                .keywordsMatch(report.getKeywordsMatch())
                .formattingMatch(report.getFormattingMatch())
                .missingSkills(report.getMissingSkills())
                .recommendations(report.getRecommendations())
                .matchingPercentage(report.getMatchingPercentage())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
