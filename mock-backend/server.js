const express = require('express');
const cors = require('cors');
const multer = require('multer');
const { v4: uuidv4 } = require('uuid');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = 8080;

// Middleware
app.use(cors());
app.use(express.json());

// Configure multer for file uploads
const uploadsDir = path.join(__dirname, 'uploads');
if (!fs.existsSync(uploadsDir)) {
  fs.mkdirSync(uploadsDir, { recursive: true });
}

const upload = multer({
  dest: uploadsDir,
  limits: { fileSize: 10 * 1024 * 1024 },
  fileFilter: (req, file, cb) => {
    const allowedMimes = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document'];
    if (allowedMimes.includes(file.mimetype)) {
      cb(null, true);
    } else {
      cb(new Error('Invalid file type. Only PDF and DOCX allowed.'));
    }
  }
});

// In-memory storage for demonstration
let resumes = {};
let jobDescriptions = {};
let atsReports = {};

// ==================== RESUME APIs ====================

// POST /api/resume/upload
app.post('/api/resume/upload', upload.single('file'), (req, res) => {
  try {
    if (!req.file) {
      return res.status(400).json({ error: 'No file uploaded' });
    }

    const resumeId = uuidv4();
    
    // Mock parsed resume data
    const resumeData = {
      id: resumeId,
      name: 'John Doe',
      email: 'john.doe@example.com',
      phone: '+1 (555) 123-4567',
      fileName: req.file.originalname,
      atsScore: 78,
      uploadedAt: new Date().toISOString(),
      skills: [
        { skillName: 'Java' },
        { skillName: 'Spring Boot' },
        { skillName: 'REST APIs' },
        { skillName: 'PostgreSQL' },
        { skillName: 'Microservices' },
        { skillName: 'Docker' },
        { skillName: 'Git' },
        { skillName: 'AWS' },
        { skillName: 'JavaScript' },
        { skillName: 'React' }
      ],
      education: [
        {
          degree: 'Master of Computer Applications (MCA)',
          college: 'Delhi University',
          year: '2023'
        },
        {
          degree: 'Bachelor of Technology (B.Tech)',
          college: 'Tech Institute',
          year: '2021'
        }
      ],
      experience: [
        {
          company: 'Tech Company A',
          role: 'Senior Backend Developer',
          duration: '2 years'
        },
        {
          company: 'Tech Company B',
          role: 'Backend Developer',
          duration: '1.5 years'
        }
      ],
      projects: [
        {
          projectName: 'E-Commerce Platform',
          description: 'Built scalable e-commerce platform using Spring Boot and PostgreSQL',
          technologies: 'Java, Spring Boot, PostgreSQL, Docker'
        },
        {
          projectName: 'Task Management System',
          description: 'Developed REST APIs for task management with React frontend',
          technologies: 'Java, Spring Boot, React, MongoDB'
        }
      ]
    };

    resumes[resumeId] = resumeData;

    res.json({ resume: resumeData });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// GET /api/resume/:id
app.get('/api/resume/:id', (req, res) => {
  const resume = resumes[req.params.id];
  if (!resume) {
    return res.status(404).json({ error: 'Resume not found' });
  }
  res.json(resume);
});

// DELETE /api/resume/:id
app.delete('/api/resume/:id', (req, res) => {
  if (resumes[req.params.id]) {
    delete resumes[req.params.id];
    res.json({ message: 'Resume deleted successfully' });
  } else {
    res.status(404).json({ error: 'Resume not found' });
  }
});

// ==================== JOB DESCRIPTION APIs ====================

// POST /api/job/upload
app.post('/api/job/upload', (req, res) => {
  try {
    const { title, description } = req.body;

    if (!description) {
      return res.status(400).json({ error: 'Job description is required' });
    }

    const jobId = uuidv4();
    const jobData = {
      id: jobId,
      title: title || 'Job Description',
      description: description,
      uploadedAt: new Date().toISOString(),
      requiredSkills: ['Java', 'Spring Boot', 'PostgreSQL', 'REST APIs', 'Microservices'],
      keywords: ['backend', 'developer', 'spring', 'java', 'api']
    };

    jobDescriptions[jobId] = jobData;

    res.json(jobData);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// GET /api/job/:id
app.get('/api/job/:id', (req, res) => {
  const job = jobDescriptions[req.params.id];
  if (!job) {
    return res.status(404).json({ error: 'Job description not found' });
  }
  res.json(job);
});

// ==================== ATS ANALYSIS APIs ====================

// POST /api/ats/analyze
app.post('/api/ats/analyze', (req, res) => {
  try {
    const { resumeId, jobDescriptionId } = req.body;

    const resume = resumes[resumeId];
    const job = jobDescriptions[jobDescriptionId];

    if (!resume || !job) {
      return res.status(404).json({ error: 'Resume or Job Description not found' });
    }

    // Mock ATS scoring calculation
    const skillsMatch = 85;
    const experienceMatch = 75;
    const projectsMatch = 70;
    const educationMatch = 90;
    const keywordsMatch = 80;
    const formattingMatch = 95;

    const atsScore = 
      (skillsMatch * 0.40) +
      (experienceMatch * 0.20) +
      (projectsMatch * 0.15) +
      (educationMatch * 0.10) +
      (keywordsMatch * 0.10) +
      (formattingMatch * 0.05);

    const report = {
      id: uuidv4(),
      resumeId: resumeId,
      jobDescriptionId: jobDescriptionId,
      atsScore: Math.round(atsScore),
      skillsMatch: skillsMatch,
      experienceMatch: experienceMatch,
      projectsMatch: projectsMatch,
      educationMatch: educationMatch,
      keywordsMatch: keywordsMatch,
      formattingMatch: formattingMatch,
      matchingPercentage: Math.round(atsScore),
      missingSkills: [
        'Kubernetes',
        'Docker Swarm',
        'CI/CD Pipeline'
      ],
      recommendations: [
        'Add missing skills: Docker, Kubernetes, Cloud Infrastructure',
        'Improve project descriptions with quantifiable metrics',
        'Highlight achievements with specific numbers and percentages',
        'Add more technical keywords from job description',
        'Use standard formatting and ATS-friendly fonts'
      ],
      createdAt: new Date().toISOString()
    };

    atsReports[report.id] = report;
    resumes[resumeId].atsScore = Math.round(atsScore);

    res.json(report);
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
});

// GET /api/ats/report/:id
app.get('/api/ats/report/:id', (req, res) => {
  const report = atsReports[req.params.id];
  if (!report) {
    return res.status(404).json({ error: 'Report not found' });
  }
  res.json(report);
});

// ==================== DASHBOARD APIs ====================

// GET /api/dashboard
app.get('/api/dashboard', (req, res) => {
  const resumeCount = Object.keys(resumes).length;
  const averageScore = resumeCount > 0
    ? Math.round(Object.values(resumes).reduce((sum, r) => sum + (r.atsScore || 0), 0) / resumeCount)
    : 0;

  res.json({
    totalResumes: resumeCount,
    averageAtsScore: averageScore,
    totalJobDescriptions: Object.keys(jobDescriptions).length,
    reportsGenerated: Object.keys(atsReports).length,
    recentResumes: Object.values(resumes).slice(-5),
    recentReports: Object.values(atsReports).slice(-5)
  });
});

// ==================== HEALTH CHECK ====================

app.get('/api/health', (req, res) => {
  res.json({ status: 'OK', timestamp: new Date().toISOString() });
});

// ==================== ERROR HANDLING ====================

app.use((err, req, res, next) => {
  console.error(err.stack);
  res.status(500).json({ error: err.message || 'Internal server error' });
});

// Start server
app.listen(PORT, () => {
  console.log(`
╔════════════════════════════════════════════════════════╗
║   ATS RESUME ANALYZER - MOCK BACKEND SERVER            ║
╚════════════════════════════════════════════════════════╝

✓ Server running on: http://localhost:${PORT}
✓ API Base URL: http://localhost:${PORT}/api

Available Endpoints:
  Resume Management:
    POST   /api/resume/upload
    GET    /api/resume/:id
    DELETE /api/resume/:id

  Job Description:
    POST   /api/job/upload
    GET    /api/job/:id

  ATS Analysis:
    POST   /api/ats/analyze
    GET    /api/ats/report/:id

  Dashboard:
    GET    /api/dashboard
    GET    /api/health

Frontend: http://localhost:3000
Backend:  http://localhost:${PORT}

Press Ctrl+C to stop the server
════════════════════════════════════════════════════════
  `);
});
