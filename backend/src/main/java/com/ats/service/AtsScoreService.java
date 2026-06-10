package com.ats.service;

import com.ats.entity.*;
import com.ats.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

/**
 * Service for calculating ATS score
 * Formula:
 * ATS Score = (Skills × 0.40) + (Experience × 0.20) + (Projects × 0.15) + 
 *             (Education × 0.10) + (Keywords × 0.10) + (Formatting × 0.05)
 */
@Service
@Slf4j
public class AtsScoreService {

    private static final double SKILLS_WEIGHT = 0.40;
    private static final double EXPERIENCE_WEIGHT = 0.20;
    private static final double PROJECTS_WEIGHT = 0.15;
    private static final double EDUCATION_WEIGHT = 0.10;
    private static final double KEYWORDS_WEIGHT = 0.10;
    private static final double FORMATTING_WEIGHT = 0.05;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private JobDescriptionRepository jobDescriptionRepository;

    /**
     * Calculate skills match score
     */
    public Double calculateSkillsMatch(Resume resume, JobDescription jobDescription) {
        List<String> resumeSkills = skillRepository.findSkillNamesByResumeId(resume.getId())
                .stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        String jdLower = jobDescription.getDescription().toLowerCase();
        
        if (resumeSkills.isEmpty()) {
            return 0.0;
        }

        long matchedSkills = resumeSkills.stream()
                .filter(jdLower::contains)
                .count();

        return (double) matchedSkills / resumeSkills.size() * 100;
    }

    /**
     * Calculate experience match score
     */
    public Double calculateExperienceMatch(Resume resume, JobDescription jobDescription) {
        List<Experience> experiences = resume.getExperience();
        
        if (experiences.isEmpty()) {
            return 0.0;
        }

        String jdLower = jobDescription.getDescription().toLowerCase();
        
        // Check for experience-related keywords
        String[] experienceKeywords = {"years", "experience", "worked", "developed", "designed", 
                                       "implemented", "managed", "led", "architected"};
        
        long matchedKeywords = Arrays.stream(experienceKeywords)
                .filter(jdLower::contains)
                .count();

        double score = 0.0;
        
        // Base score from experience count
        score += Math.min(experiences.size() * 20, 70);
        
        // Additional points for matching keywords
        score += Math.min(matchedKeywords * 5, 30);

        return Math.min(score, 100);
    }

    /**
     * Calculate projects match score
     */
    public Double calculateProjectsMatch(Resume resume, JobDescription jobDescription) {
        List<Project> projects = resume.getProjects();
        
        if (projects.isEmpty()) {
            return 0.0;
        }

        String jdLower = jobDescription.getDescription().toLowerCase();
        
        long matchedProjects = projects.stream()
                .filter(p -> p.getTechnologies() != null && 
                           Arrays.stream(p.getTechnologies().split(","))
                                 .anyMatch(tech -> jdLower.contains(tech.toLowerCase().trim())))
                .count();

        return (double) matchedProjects / projects.size() * 100;
    }

    /**
     * Calculate education match score
     */
    public Double calculateEducationMatch(Resume resume, JobDescription jobDescription) {
        List<Education> educationList = resume.getEducation();
        
        if (educationList.isEmpty()) {
            return 0.0;
        }

        String jdLower = jobDescription.getDescription().toLowerCase();
        
        // Score based on education level
        long relevantEducation = educationList.stream()
                .filter(e -> jdLower.contains(e.getDegree().toLowerCase()) ||
                            jdLower.contains(e.getSpecialization() != null ? e.getSpecialization().toLowerCase() : ""))
                .count();

        // Base score for having education
        double score = 50;
        
        // Additional points for matching specialization
        if (relevantEducation > 0) {
            score += 50;
        }

        return Math.min(score, 100);
    }

    /**
     * Calculate keywords match score
     */
    public Double calculateKeywordsMatch(Resume resume, JobDescription jobDescription) {
        String resumeText = resume.getFileContent().toLowerCase();
        String jdText = jobDescription.getDescription().toLowerCase();
        
        // Extract keywords from JD
        List<String> jdKeywords = extractKeywords(jdText);
        
        if (jdKeywords.isEmpty()) {
            return 0.0;
        }

        long matchedKeywords = jdKeywords.stream()
                .filter(resumeText::contains)
                .count();

        return (double) matchedKeywords / jdKeywords.size() * 100;
    }

    /**
     * Calculate formatting score
     */
    public Double calculateFormattingScore(Resume resume) {
        String content = resume.getFileContent();
        double score = 50; // Base score

        // Check for proper structure
        if (content.contains("experience") || content.contains("Experience")) score += 10;
        if (content.contains("education") || content.contains("Education")) score += 10;
        if (content.contains("skills") || content.contains("Skills")) score += 10;
        if (content.contains("project") || content.contains("Project")) score += 10;
        if (content.contains("email") || content.contains("phone") || content.contains("contact")) score += 10;

        return Math.min(score, 100);
    }

    /**
     * Calculate overall ATS score
     */
    public Double calculateAtsScore(Resume resume, JobDescription jobDescription) {
        Double skillsMatch = calculateSkillsMatch(resume, jobDescription);
        Double experienceMatch = calculateExperienceMatch(resume, jobDescription);
        Double projectsMatch = calculateProjectsMatch(resume, jobDescription);
        Double educationMatch = calculateEducationMatch(resume, jobDescription);
        Double keywordsMatch = calculateKeywordsMatch(resume, jobDescription);
        Double formattingScore = calculateFormattingScore(resume);

        Double atsScore = (skillsMatch * SKILLS_WEIGHT) +
                         (experienceMatch * EXPERIENCE_WEIGHT) +
                         (projectsMatch * PROJECTS_WEIGHT) +
                         (educationMatch * EDUCATION_WEIGHT) +
                         (keywordsMatch * KEYWORDS_WEIGHT) +
                         (formattingScore * FORMATTING_WEIGHT);

        log.info("ATS Score Calculation - Skills: {}, Experience: {}, Projects: {}, Education: {}, Keywords: {}, Formatting: {}, Total: {}",
                 skillsMatch, experienceMatch, projectsMatch, educationMatch, keywordsMatch, formattingScore, atsScore);

        return Math.min(atsScore / 100, 100.0); // Normalize to 0-100
    }

    /**
     * Extract keywords from text
     */
    private List<String> extractKeywords(String text) {
        // Split text into words and filter
        return Arrays.stream(text.split("[^a-z0-9+#]+"))
                .filter(word -> word.length() > 2)
                .distinct()
                .limit(50)
                .collect(Collectors.toList());
    }

    /**
     * Detect missing skills
     */
    public List<String> detectMissingSkills(Resume resume, JobDescription jobDescription) {
        List<String> resumeSkills = skillRepository.findSkillNamesByResumeId(resume.getId())
                .stream()
                .map(String::toLowerCase)
                .collect(Collectors.toList());

        String jdText = jobDescription.getDescription().toLowerCase();
        
        // Common technical skills to check
        List<String> commonSkills = Arrays.asList(
            "java", "python", "javascript", "spring boot", "react", "angular",
            "mysql", "postgresql", "mongodb", "docker", "kubernetes",
            "rest api", "microservices", "aws", "azure", "jenkins"
        );

        return commonSkills.stream()
                .filter(skill -> jdText.contains(skill) && !resumeSkills.contains(skill))
                .collect(Collectors.toList());
    }

    /**
     * Generate recommendations
     */
    public List<String> generateRecommendations(Resume resume, JobDescription jobDescription, AtsReport report) {
        List<String> recommendations = new ArrayList<>();

        if (report.getSkillsMatch() < 70) {
            recommendations.add("❌ Add missing technical skills: " + String.join(", ", detectMissingSkills(resume, jobDescription)));
        }

        if (report.getExperienceMatch() < 70) {
            recommendations.add("✔ Highlight more specific experience with measurable results");
        }

        if (report.getProjectsMatch() < 70) {
            recommendations.add("✔ Add projects that showcase relevant technologies");
        }

        if (report.getFormattingMatch() < 80) {
            recommendations.add("✔ Improve resume formatting and structure");
        }

        if (recommendations.isEmpty()) {
            recommendations.add("✔ Your resume matches the job description well!");
        }

        return recommendations;
    }
}
