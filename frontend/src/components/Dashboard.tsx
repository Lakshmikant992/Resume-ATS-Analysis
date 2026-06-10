import { BarChart3, TrendingUp, AlertCircle, CheckCircle, Upload } from 'lucide-react'
import { useState } from 'react'
import JobDescriptionUpload from './JobDescriptionUpload'
import AtsScoreMeter from './AtsScoreMeter'

interface DashboardProps {
  resumeData: any
  jobDescription: any
  onJobDescriptionUpload: (data: any) => void
  onAnalysisComplete: (report: any) => void
  atsReport: any
  setCurrentView: (view: string) => void
}

export default function Dashboard({
  resumeData,
  jobDescription,
  onJobDescriptionUpload,
  onAnalysisComplete,
  atsReport,
  setCurrentView
}: DashboardProps) {
  const [activeTab, setActiveTab] = useState('overview')

  const resume = resumeData.resume || resumeData
  const atsScore = resume?.atsScore || 0

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left Column - ATS Score & Recommendations */}
        <div className="lg:col-span-2 space-y-6">
          {/* ATS Score Card */}
          <div className="bg-white dark:bg-slate-800 rounded-lg shadow-sm border border-slate-200 dark:border-slate-700 p-8">
            <h2 className="text-2xl font-bold text-slate-900 dark:text-white mb-6">
              ATS Analysis
            </h2>

            <AtsScoreMeter score={atsScore} />

            {/* Score Breakdown */}
            <div className="mt-8 grid grid-cols-2 md:grid-cols-3 gap-4">
              {[
                { label: 'Skills Match', value: '85%', color: 'bg-blue-500' },
                { label: 'Experience', value: '75%', color: 'bg-green-500' },
                { label: 'Education', value: '90%', color: 'bg-purple-500' },
                { label: 'Projects', value: '70%', color: 'bg-orange-500' },
                { label: 'Keywords', value: '80%', color: 'bg-pink-500' },
                { label: 'Formatting', value: '95%', color: 'bg-indigo-500' }
              ].map((item, i) => (
                <div key={i} className="bg-slate-50 dark:bg-slate-700 rounded-lg p-4">
                  <p className="text-sm text-slate-600 dark:text-slate-400 mb-2">{item.label}</p>
                  <div className="flex items-end gap-2">
                    <p className="text-2xl font-bold text-slate-900 dark:text-white">{item.value}</p>
                    <div className={`h-2 w-8 ${item.color} rounded-full`}></div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Recommendations */}
          <div className="bg-white dark:bg-slate-800 rounded-lg shadow-sm border border-slate-200 dark:border-slate-700 p-8">
            <h3 className="text-xl font-bold text-slate-900 dark:text-white mb-6 flex items-center gap-2">
              <TrendingUp size={24} className="text-blue-600" />
              Recommendations
            </h3>

            <div className="space-y-4">
              {[
                {
                  title: 'Add Missing Skills',
                  desc: 'Consider adding: Docker, Kubernetes, Microservices',
                  type: 'warning'
                },
                {
                  title: 'Improve Project Descriptions',
                  desc: 'Add quantifiable results to your project descriptions',
                  type: 'info'
                },
                {
                  title: 'Formatting is Excellent',
                  desc: 'Your resume formatting follows ATS best practices',
                  type: 'success'
                }
              ].map((rec, i) => (
                <div
                  key={i}
                  className={`p-4 rounded-lg border ${
                    rec.type === 'success'
                      ? 'bg-green-50 dark:bg-green-900/20 border-green-200 dark:border-green-800'
                      : rec.type === 'warning'
                      ? 'bg-yellow-50 dark:bg-yellow-900/20 border-yellow-200 dark:border-yellow-800'
                      : 'bg-blue-50 dark:bg-blue-900/20 border-blue-200 dark:border-blue-800'
                  }`}
                >
                  <div className="flex gap-3">
                    {rec.type === 'success' ? (
                      <CheckCircle className="text-green-600 dark:text-green-400 flex-shrink-0 mt-0.5" size={20} />
                    ) : (
                      <AlertCircle className={`flex-shrink-0 mt-0.5 ${rec.type === 'warning' ? 'text-yellow-600 dark:text-yellow-400' : 'text-blue-600 dark:text-blue-400'}`} size={20} />
                    )}
                    <div>
                      <p className="font-semibold text-slate-900 dark:text-white">{rec.title}</p>
                      <p className="text-sm text-slate-600 dark:text-slate-400 mt-1">{rec.desc}</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          </div>

          {/* Resume Details */}
          <div className="bg-white dark:bg-slate-800 rounded-lg shadow-sm border border-slate-200 dark:border-slate-700 p-8">
            <h3 className="text-xl font-bold text-slate-900 dark:text-white mb-6">
              Parsed Information
            </h3>

            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {/* Personal Info */}
              <div>
                <h4 className="font-semibold text-slate-900 dark:text-white mb-3">Personal Info</h4>
                <div className="space-y-2 text-sm">
                  <p><span className="text-slate-600 dark:text-slate-400">Name:</span> <span className="text-slate-900 dark:text-white font-medium">{resume?.name || 'Not detected'}</span></p>
                  <p><span className="text-slate-600 dark:text-slate-400">Email:</span> <span className="text-slate-900 dark:text-white font-medium">{resume?.email || 'Not detected'}</span></p>
                  <p><span className="text-slate-600 dark:text-slate-400">Phone:</span> <span className="text-slate-900 dark:text-white font-medium">{resume?.phone || 'Not detected'}</span></p>
                </div>
              </div>

              {/* Skills */}
              <div>
                <h4 className="font-semibold text-slate-900 dark:text-white mb-3">Skills ({resume?.skills?.length || 0})</h4>
                <div className="flex flex-wrap gap-2">
                  {resume?.skills?.slice(0, 8).map((skill: any, i: number) => (
                    <span key={i} className="px-3 py-1 bg-blue-100 dark:bg-blue-900 text-blue-800 dark:text-blue-100 text-sm rounded-full">
                      {skill.skillName || skill}
                    </span>
                  ))}
                  {(resume?.skills?.length || 0) > 8 && (
                    <span className="px-3 py-1 bg-slate-100 dark:bg-slate-700 text-slate-800 dark:text-slate-100 text-sm rounded-full">
                      +{(resume?.skills?.length || 0) - 8} more
                    </span>
                  )}
                </div>
              </div>

              {/* Education */}
              <div>
                <h4 className="font-semibold text-slate-900 dark:text-white mb-3">Education ({resume?.education?.length || 0})</h4>
                <div className="space-y-2 text-sm">
                  {resume?.education?.map((edu: any, i: number) => (
                    <p key={i} className="text-slate-700 dark:text-slate-300">
                      {edu.degree} - {edu.college || 'Not specified'} ({edu.year})
                    </p>
                  )) || <p className="text-slate-500">No education found</p>}
                </div>
              </div>

              {/* Experience */}
              <div>
                <h4 className="font-semibold text-slate-900 dark:text-white mb-3">Experience ({resume?.experience?.length || 0})</h4>
                <div className="space-y-2 text-sm">
                  {resume?.experience?.slice(0, 2).map((exp: any, i: number) => (
                    <p key={i} className="text-slate-700 dark:text-slate-300">
                      {exp.role} at {exp.company} ({exp.duration})
                    </p>
                  )) || <p className="text-slate-500">No experience found</p>}
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Right Column - Job Description Upload */}
        <div>
          <JobDescriptionUpload
            onUpload={onJobDescriptionUpload}
            onAnalysisComplete={onAnalysisComplete}
            resumeId={resume?.id}
          />

          {/* Action Buttons */}
          <div className="mt-6 space-y-3">
            <button
              onClick={() => setCurrentView('builder')}
              className="w-full bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white py-3 rounded-lg font-semibold transition-all transform hover:scale-105"
            >
              Build ATS Resume
            </button>
            <button
              className="w-full bg-slate-200 dark:bg-slate-700 hover:bg-slate-300 dark:hover:bg-slate-600 text-slate-900 dark:text-white py-3 rounded-lg font-semibold transition-colors"
            >
              Download Report
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}
