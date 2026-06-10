package com.ats.service;

import com.ats.entity.*;
import com.ats.repository.*;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.stream.Collectors;

/**
 * Service for generating PDF reports
 */
@Service
@Slf4j
public class PdfGenerationService {

    /**
     * Generate ATS Report PDF
     */
    public byte[] generateAtsReportPdf(AtsReport report) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(byteArrayOutputStream);
        Document document = new Document(new com.itextpdf.kernel.pdf.PdfDocument(writer));

        // Title
        document.add(new Paragraph("ATS Analysis Report")
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER));

        document.add(new Paragraph(" "));

        // Resume and Job Info
        document.add(new Paragraph("Resume: " + report.getResume().getName()));
        document.add(new Paragraph("Job Title: " + report.getJobDescription().getTitle()));
        document.add(new Paragraph(" "));

        // ATS Score
        document.add(new Paragraph("ATS Score Analysis")
                .setBold()
                .setFontSize(14));

        Table scoreTable = new Table(2);
        scoreTable.addCell("Metric");
        scoreTable.addCell("Score");
        scoreTable.addCell("Skills Match");
        scoreTable.addCell(String.format("%.2f%%", report.getSkillsMatch()));
        scoreTable.addCell("Experience Match");
        scoreTable.addCell(String.format("%.2f%%", report.getExperienceMatch()));
        scoreTable.addCell("Projects Match");
        scoreTable.addCell(String.format("%.2f%%", report.getProjectsMatch()));
        scoreTable.addCell("Education Match");
        scoreTable.addCell(String.format("%.2f%%", report.getEducationMatch()));
        scoreTable.addCell("Keywords Match");
        scoreTable.addCell(String.format("%.2f%%", report.getKeywordsMatch()));
        scoreTable.addCell("Formatting");
        scoreTable.addCell(String.format("%.2f%%", report.getFormattingMatch()));
        scoreTable.addCell("Overall ATS Score");
        scoreTable.addCell(String.format("%.2f/100", report.getAtsScore()));

        document.add(scoreTable);
        document.add(new Paragraph(" "));

        // Missing Skills
        if (report.getMissingSkills() != null && !report.getMissingSkills().isEmpty()) {
            document.add(new Paragraph("Missing Skills")
                    .setBold()
                    .setFontSize(12));
            document.add(new Paragraph(report.getMissingSkills()));
            document.add(new Paragraph(" "));
        }

        // Recommendations
        if (report.getRecommendations() != null && !report.getRecommendations().isEmpty()) {
            document.add(new Paragraph("Recommendations")
                    .setBold()
                    .setFontSize(12));
            for (String rec : report.getRecommendations().split("\n")) {
                document.add(new Paragraph(rec));
            }
        }

        document.close();
        return byteArrayOutputStream.toByteArray();
    }

    /**
     * Generate Resume PDF (ATS-friendly format)
     */
    public byte[] generateResumePdf(Resume resume) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(byteArrayOutputStream);
        Document document = new Document(new com.itextpdf.kernel.pdf.PdfDocument(writer));

        // Header
        document.add(new Paragraph(resume.getName())
                .setFontSize(18)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER));

        StringBuilder header = new StringBuilder();
        if (resume.getEmail() != null) header.append(resume.getEmail());
        if (resume.getPhone() != null) {
            if (header.length() > 0) header.append(" | ");
            header.append(resume.getPhone());
        }

        if (header.length() > 0) {
            document.add(new Paragraph(header.toString())
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(10));
        }

        document.add(new Paragraph(" "));

        // Skills
        if (!resume.getSkills().isEmpty()) {
            document.add(new Paragraph("TECHNICAL SKILLS")
                    .setBold()
                    .setFontSize(12));

            String skillsText = resume.getSkills().stream()
                    .map(Skill::getSkillName)
                    .collect(Collectors.joining(", "));
            document.add(new Paragraph(skillsText));
            document.add(new Paragraph(" "));
        }

        // Experience
        if (!resume.getExperience().isEmpty()) {
            document.add(new Paragraph("EXPERIENCE")
                    .setBold()
                    .setFontSize(12));

            for (Experience exp : resume.getExperience()) {
                document.add(new Paragraph(exp.getRole() + " at " + exp.getCompany())
                        .setBold());
                document.add(new Paragraph("Duration: " + exp.getStartDate() + " to " + 
                        (exp.getIsCurrentlyWorking() ? "Present" : exp.getEndDate())));
                if (exp.getDescription() != null) {
                    document.add(new Paragraph(exp.getDescription()));
                }
                document.add(new Paragraph(" "));
            }
        }

        // Education
        if (!resume.getEducation().isEmpty()) {
            document.add(new Paragraph("EDUCATION")
                    .setBold()
                    .setFontSize(12));

            for (Education edu : resume.getEducation()) {
                document.add(new Paragraph(edu.getDegree() + " in " + edu.getSpecialization())
                        .setBold());
                document.add(new Paragraph(edu.getCollege() + " (" + edu.getGraduationYear() + ")"));
                document.add(new Paragraph(" "));
            }
        }

        // Projects
        if (!resume.getProjects().isEmpty()) {
            document.add(new Paragraph("PROJECTS")
                    .setBold()
                    .setFontSize(12));

            for (Project proj : resume.getProjects()) {
                document.add(new Paragraph(proj.getProjectName())
                        .setBold());
                if (proj.getDescription() != null) {
                    document.add(new Paragraph(proj.getDescription()));
                }
                if (proj.getTechnologies() != null) {
                    document.add(new Paragraph("Technologies: " + proj.getTechnologies()));
                }
                document.add(new Paragraph(" "));
            }
        }

        document.close();
        return byteArrayOutputStream.toByteArray();
    }
}
