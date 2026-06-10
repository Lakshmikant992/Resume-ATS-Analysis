package com.ats.controller;

import com.ats.entity.AtsReport;
import com.ats.entity.Resume;
import com.ats.repository.AtsReportRepository;
import com.ats.repository.ResumeRepository;
import com.ats.service.PdfGenerationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/download")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"})
@Slf4j
public class DownloadController {

    @Autowired
    private PdfGenerationService pdfGenerationService;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private AtsReportRepository atsReportRepository;

    /**
     * Download ATS Report as PDF
     */
    @GetMapping("/ats-report/{reportId}")
    public ResponseEntity<?> downloadAtsReport(@PathVariable Long reportId) {
        try {
            AtsReport report = atsReportRepository.findById(reportId)
                    .orElseThrow(() -> new RuntimeException("Report not found"));

            byte[] pdfBytes = pdfGenerationService.generateAtsReportPdf(report);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(
                    ContentDisposition.attachment()
                            .filename("ATS_Report_" + reportId + ".pdf")
                            .build()
            );
            headers.set("Content-Type", "application/pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (Exception e) {
            log.error("Error downloading ATS report", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to download report: " + e.getMessage()));
        }
    }

    /**
     * Download Resume as PDF
     */
    @GetMapping("/resume/{resumeId}")
    public ResponseEntity<?> downloadResume(@PathVariable Long resumeId) {
        try {
            Resume resume = resumeRepository.findById(resumeId)
                    .orElseThrow(() -> new RuntimeException("Resume not found"));

            byte[] pdfBytes = pdfGenerationService.generateResumePdf(resume);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentDisposition(
                    ContentDisposition.attachment()
                            .filename(resume.getName() + "_Resume.pdf")
                            .build()
            );
            headers.set("Content-Type", "application/pdf");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);

        } catch (Exception e) {
            log.error("Error downloading resume", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to download resume: " + e.getMessage()));
        }
    }
}
