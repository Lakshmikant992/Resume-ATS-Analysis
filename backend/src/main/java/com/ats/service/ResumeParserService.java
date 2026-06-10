package com.ats.service;

import com.ats.dto.*;
import com.ats.entity.*;
import com.ats.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdfdocument.PDDocument;
import org.apache.pdfbox.pdfparser.PDFParser;
import org.apache.pdfbox.pdfpage.PDPage;
import org.apache.pdfbox.pdfpage.PDPageTree;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;
import java.util.regex.*;

/**
 * Service for parsing resume documents (PDF, DOCX)
 */
@Service
@Slf4j
public class ResumeParserService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private SkillRepository skillRepository;

    // Common technical skills
    private static final List<String> COMMON_SKILLS = Arrays.asList(
        "java", "python", "javascript", "typescript", "c++", "c#", "golang", "rust", "ruby", "php",
        "spring boot", "spring", "hibernate", "jpa", "react", "angular", "vue", "express", "node.js",
        "mysql", "postgresql", "mongodb", "redis", "cassandra", "elasticsearch",
        "docker", "kubernetes", "jenkins", "git", "github", "gitlab",
        "aws", "azure", "gcp", "heroku",
        "html", "css", "sql", "rest api", "graphql",
        "apache kafka", "rabbitmq", "activemq",
        "microservices", "rest", "soap", "rpc",
        "junit", "testng", "mockito", "selenium",
        "maven", "gradle", "npm", "pip",
        "linux", "windows", "macos", "unix"
    );

    /**
     * Extract text from PDF file
     */
    public String extractTextFromPdf(MultipartFile file) throws IOException {
        StringBuilder text = new StringBuilder();
        try (InputStream is = file.getInputStream()) {
            PDDocument document = PDDocument.load(is);
            PDFTextStripper stripper = new PDFTextStripper();
            text.append(stripper.getText(document));
            document.close();
        } catch (Exception e) {
            log.error("Error extracting text from PDF: {}", e.getMessage());
            throw new RuntimeException("Failed to extract text from PDF", e);
        }
        return text.toString();
    }

    /**
     * Extract text from DOCX file
     */
    public String extractTextFromDocx(MultipartFile file) throws IOException {
        StringBuilder text = new StringBuilder();
        try (InputStream is = file.getInputStream()) {
            XWPFDocument document = new XWPFDocument(is);
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }
            document.close();
        } catch (Exception e) {
            log.error("Error extracting text from DOCX: {}", e.getMessage());
            throw new RuntimeException("Failed to extract text from DOCX", e);
        }
        return text.toString();
    }

    /**
     * Extract contact information from resume text
     */
    public Map<String, String> extractContactInfo(String resumeText) {
        Map<String, String> contactInfo = new HashMap<>();

        // Extract email
        Pattern emailPattern = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
        Matcher emailMatcher = emailPattern.matcher(resumeText);
        if (emailMatcher.find()) {
            contactInfo.put("email", emailMatcher.group());
        }

        // Extract phone
        Pattern phonePattern = Pattern.compile("(\\+?\\d{1,3}[-.]?)?\\(?\\d{3}\\)?[-.]?\\d{3}[-.]?\\d{4}");
        Matcher phoneMatcher = phonePattern.matcher(resumeText);
        if (phoneMatcher.find()) {
            contactInfo.put("phone", phoneMatcher.group().replaceAll("[^0-9+]", ""));
        }

        // Extract name (first line typically contains name)
        String[] lines = resumeText.split("\n");
        if (lines.length > 0) {
            String firstLine = lines[0].trim();
            if (!firstLine.isEmpty() && firstLine.length() < 100) {
                contactInfo.put("name", firstLine);
            }
        }

        return contactInfo;
    }

    /**
     * Extract skills from resume text
     */
    public List<String> extractSkills(String resumeText) {
        List<String> foundSkills = new ArrayList<>();
        String lowerText = resumeText.toLowerCase();

        for (String skill : COMMON_SKILLS) {
            if (lowerText.contains(skill)) {
                foundSkills.add(skill);
            }
        }

        // Remove duplicates and sort
        return foundSkills.stream()
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Extract education information
     */
    public List<String> extractEducation(String resumeText) {
        List<String> education = new ArrayList<>();
        String lowerText = resumeText.toLowerCase();

        Pattern educationPattern = Pattern.compile(
            "(bachelor|b\\.?e\\.?|b\\.?tech|b\\.?sc|master|m\\.?e\\.?|m\\.?tech|m\\.?sc|mba|phd|diploma)\\s*(?:in|of)?\\s*([a-zA-Z\\s&]+?)(?:\\,|\\n|at|from)"
        );

        Matcher matcher = educationPattern.matcher(lowerText);
        while (matcher.find()) {
            education.add(matcher.group());
        }

        return education;
    }

    /**
     * Extract experience information
     */
    public List<String> extractExperience(String resumeText) {
        List<String> experience = new ArrayList<>();

        Pattern experiencePattern = Pattern.compile(
            "([A-Z][a-zA-Z\\s]+)\\s*(?:·|-|–|~)?\\s*(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-zA-Z]*\\s*\\d{4}"
        );

        Matcher matcher = experiencePattern.matcher(resumeText);
        while (matcher.find() && experience.size() < 10) {
            experience.add(matcher.group());
        }

        return experience;
    }

    /**
     * Save resume with parsed data
     */
    public Resume saveResume(MultipartFile file, String extractedText) throws IOException {
        Map<String, String> contactInfo = extractContactInfo(extractedText);

        Resume resume = Resume.builder()
                .name(contactInfo.getOrDefault("name", "Unknown"))
                .email(contactInfo.get("email"))
                .phone(contactInfo.get("phone"))
                .fileName(file.getOriginalFilename())
                .fileContent(extractedText)
                .build();

        Resume savedResume = resumeRepository.save(resume);

        // Save skills
        List<String> skills = extractSkills(extractedText);
        for (String skill : skills) {
            Skill skillEntity = Skill.builder()
                    .skillName(skill)
                    .proficiencyLevel("INTERMEDIATE")
                    .resume(savedResume)
                    .build();
            skillRepository.save(skillEntity);
        }

        return savedResume;
    }
}
