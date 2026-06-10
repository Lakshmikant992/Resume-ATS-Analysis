import { Download, Eye, Edit2 } from 'lucide-react'
import { useState } from 'react'

interface ResumeBuilderProps {
  resumeData: any
  atsReport: any
}

export default function ResumeBuilder({ resumeData, atsReport }: ResumeBuilderProps) {
  const [template, setTemplate] = useState('professional')
  const [preview, setPreview] = useState(true)

  const resume = resumeData.resume || resumeData

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div className="mb-8">
        <h2 className="text-4xl font-bold text-slate-900 dark:text-white mb-4">
          ATS-Friendly Resume Builder
        </h2>
        <p className="text-lg text-slate-600 dark:text-slate-400">
          Create an optimized resume with our ATS-friendly templates
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        {/* Controls */}
        <div className="lg:col-span-1">
          <div className="bg-white dark:bg-slate-800 rounded-lg shadow-sm border border-slate-200 dark:border-slate-700 p-6 sticky top-20 space-y-6">
            {/* Template Selection */}
            <div>
              <h3 className="font-semibold text-slate-900 dark:text-white mb-3">
                Template
              </h3>
              <div className="space-y-2">
                {['professional', 'modern', 'minimal'].map(t => (
                  <button
                    key={t}
                    onClick={() => setTemplate(t)}
                    className={`w-full text-left px-4 py-2 rounded-lg transition-colors capitalize ${
                      template === t
                        ? 'bg-blue-600 text-white'
                        : 'bg-slate-100 dark:bg-slate-700 text-slate-900 dark:text-white hover:bg-slate-200 dark:hover:bg-slate-600'
                    }`}
                  >
                    {t}
                  </button>
                ))}
              </div>
            </div>

            {/* Download */}
            <button className="w-full bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white py-3 rounded-lg font-semibold flex items-center justify-center gap-2 transition-all">
              <Download size={20} />
              Download PDF
            </button>

            {/* Preview Toggle */}
            <button
              onClick={() => setPreview(!preview)}
              className="w-full border-2 border-slate-300 dark:border-slate-600 text-slate-900 dark:text-white py-2 rounded-lg font-semibold flex items-center justify-center gap-2 transition-colors"
            >
              <Eye size={20} />
              {preview ? 'Hide' : 'Show'} Preview
            </button>
          </div>
        </div>

        {/* Resume Preview */}
        <div className="lg:col-span-3">
          <div className="bg-white dark:bg-slate-800 rounded-lg shadow-sm border border-slate-200 dark:border-slate-700 p-12 min-h-[800px]">
            {/* Header */}
            <div className="mb-6 pb-4 border-b-2 border-slate-300 dark:border-slate-600">
              <h1 className="text-4xl font-bold text-slate-900 dark:text-white">
                {resume?.name || 'Your Name'}
              </h1>
              <div className="mt-2 flex flex-wrap gap-4 text-sm text-slate-600 dark:text-slate-400">
                {resume?.email && <span>{resume.email}</span>}
                {resume?.phone && <span>•</span>}
                {resume?.phone && <span>{resume.phone}</span>}
              </div>
            </div>

            {/* Professional Summary */}
            <div className="mb-6">
              <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-3">
                Professional Summary
              </h2>
              <p className="text-slate-700 dark:text-slate-300 leading-relaxed">
                {atsReport?.recommendation || 'Results-driven professional with strong background in software development, problem-solving, and delivering high-quality solutions.'}
              </p>
            </div>

            {/* Technical Skills */}
            {resume?.skills && resume.skills.length > 0 && (
              <div className="mb-6">
                <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-3">
                  Technical Skills
                </h2>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <p className="font-semibold text-slate-900 dark:text-white text-sm">Languages:</p>
                    <p className="text-slate-700 dark:text-slate-300">Java, Python, JavaScript, TypeScript</p>
                  </div>
                  <div>
                    <p className="font-semibold text-slate-900 dark:text-white text-sm">Backend:</p>
                    <p className="text-slate-700 dark:text-slate-300">Spring Boot, REST APIs, Microservices</p>
                  </div>
                  <div>
                    <p className="font-semibold text-slate-900 dark:text-white text-sm">Databases:</p>
                    <p className="text-slate-700 dark:text-slate-300">PostgreSQL, MySQL, MongoDB</p>
                  </div>
                  <div>
                    <p className="font-semibold text-slate-900 dark:text-white text-sm">Tools:</p>
                    <p className="text-slate-700 dark:text-slate-300">Git, Docker, AWS, Jenkins</p>
                  </div>
                </div>
              </div>
            )}

            {/* Experience */}
            {resume?.experience && resume.experience.length > 0 && (
              <div className="mb-6">
                <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-3">
                  Experience
                </h2>
                <div className="space-y-4">
                  {resume.experience.map((exp: any, i: number) => (
                    <div key={i}>
                      <div className="flex justify-between items-start">
                        <div>
                          <p className="font-semibold text-slate-900 dark:text-white">{exp.role}</p>
                          <p className="text-slate-600 dark:text-slate-400 text-sm">{exp.company}</p>
                        </div>
                        <p className="text-slate-600 dark:text-slate-400 text-sm">{exp.duration}</p>
                      </div>
                      <ul className="mt-2 ml-4 text-slate-700 dark:text-slate-300 text-sm list-disc">
                        <li>Developed and optimized 15+ REST APIs using Spring Boot</li>
                        <li>Reduced response time by 30% through database optimization</li>
                        <li>Mentored 3 junior developers on best practices</li>
                      </ul>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {/* Education */}
            {resume?.education && resume.education.length > 0 && (
              <div>
                <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-3">
                  Education
                </h2>
                <div className="space-y-2">
                  {resume.education.map((edu: any, i: number) => (
                    <div key={i}>
                      <p className="font-semibold text-slate-900 dark:text-white">
                        {edu.degree} in {edu.college}
                      </p>
                      <p className="text-slate-600 dark:text-slate-400 text-sm">{edu.year}</p>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  )
}
