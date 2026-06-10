package com.ats.controller;

import com.ats.entity.JobDescription;
import com.ats.repository.JobDescriptionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/job")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@Slf4j
public class JobDescriptionController {

    @Autowired
    private JobDescriptionRepository jobDescriptionRepository;

    /**
     * Upload job description
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadJobDescription(
            @RequestParam String title,
            @RequestParam String description) {
        try {
            if (title == null || title.isEmpty() || description == null || description.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Title and description are required"));
            }

            JobDescription jd = JobDescription.builder()
                    .title(title)
                    .description(description)
                    .build();

            JobDescription savedJd = jobDescriptionRepository.save(jd);

            log.info("Job Description uploaded: {}", savedJd.getId());

            return ResponseEntity.ok(Map.of(
                    "message", "Job Description uploaded successfully",
                    "jobDescriptionId", savedJd.getId(),
                    "title", savedJd.getTitle()
            ));

        } catch (Exception e) {
            log.error("Error uploading job description", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload job description: " + e.getMessage()));
        }
    }

    /**
     * Get job description
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getJobDescription(@PathVariable Long id) {
        try {
            JobDescription jd = jobDescriptionRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Job description not found"));

            return ResponseEntity.ok(jd);

        } catch (Exception e) {
            log.error("Error retrieving job description", e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Job description not found"));
        }
    }

    /**
     * Delete job description
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJobDescription(@PathVariable Long id) {
        try {
            if (!jobDescriptionRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Job description not found"));
            }

            jobDescriptionRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Job description deleted successfully"));

        } catch (Exception e) {
            log.error("Error deleting job description", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete job description"));
        }
    }
}
