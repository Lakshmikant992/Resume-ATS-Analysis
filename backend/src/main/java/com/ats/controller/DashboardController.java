package com.ats.controller;

import com.ats.repository.ResumeRepository;
import com.ats.repository.SkillRepository;
import com.ats.repository.AtsReportRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@Slf4j
public class DashboardController {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private AtsReportRepository atsReportRepository;

    /**
     * Get dashboard statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<?> getDashboardStats() {
        try {
            long totalResumes = resumeRepository.count();
            long totalReports = atsReportRepository.count();

            double averageScore = resumeRepository.findAll()
                    .stream()
                    .mapToDouble(r -> r.getAtsScore() != null ? r.getAtsScore() : 0)
                    .average()
                    .orElse(0);

            return ResponseEntity.ok(Map.of(
                    "totalResumes", totalResumes,
                    "totalReports", totalReports,
                    "averageScore", String.format("%.2f", averageScore),
                    "recentResumes", resumeRepository.findAllOrderByUploadedAtDesc()
                            .stream()
                            .limit(5)
                            .map(r -> Map.of(
                                    "id", r.getId(),
                                    "name", r.getName(),
                                    "atsScore", r.getAtsScore(),
                                    "uploadedAt", r.getUploadedAt()
                            ))
                            .toList()
            ));

        } catch (Exception e) {
            log.error("Error retrieving dashboard stats", e);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to retrieve dashboard stats"));
        }
    }
}
