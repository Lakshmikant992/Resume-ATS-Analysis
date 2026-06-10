import { Upload, Zap, BarChart3, Download } from 'lucide-react'

interface HeroProps {
  setCurrentView: (view: string) => void
}

export default function Hero({ setCurrentView }: HeroProps) {
  return (
    <div className="min-h-screen flex flex-col items-center justify-center px-4 sm:px-6 lg:px-8 pt-12 pb-20">
      {/* Main Content */}
      <div className="max-w-4xl mx-auto text-center mb-16">
        <div className="mb-8">
          <h1 className="text-5xl sm:text-6xl lg:text-7xl font-bold text-slate-900 dark:text-white mb-4 leading-tight">
            ATS Resume <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600">Analyzer</span>
          </h1>
          <p className="text-xl sm:text-2xl text-slate-600 dark:text-slate-300 mb-8 leading-relaxed">
            Optimize your resume for Applicant Tracking Systems and land your dream job
          </p>
          
          <button
            onClick={() => setCurrentView('upload')}
            className="bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white px-8 py-4 rounded-lg font-semibold text-lg transition-transform transform hover:scale-105 shadow-lg"
          >
            Start Analyzing
          </button>
        </div>

        {/* Stats */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mt-16">
          {[
            { icon: Upload, label: 'Upload Resume', desc: 'PDF or DOCX' },
            { icon: Zap, label: 'Instant Analysis', desc: 'Get ATS Score' },
            { icon: BarChart3, label: 'Smart Comparison', desc: 'Match with JD' },
            { icon: Download, label: 'Download Report', desc: 'PDF Format' }
          ].map((stat, i) => {
            const Icon = stat.icon
            return (
              <div key={i} className="bg-white dark:bg-slate-800 rounded-lg p-6 shadow-sm border border-slate-200 dark:border-slate-700">
                <Icon className="text-blue-600 dark:text-blue-400 mx-auto mb-3" size={32} />
                <h3 className="font-semibold text-slate-900 dark:text-white mb-1">{stat.label}</h3>
                <p className="text-sm text-slate-600 dark:text-slate-400">{stat.desc}</p>
              </div>
            )
          })}
        </div>
      </div>

      {/* Features Section */}
      <div className="max-w-6xl mx-auto w-full">
        <h2 className="text-4xl font-bold text-center text-slate-900 dark:text-white mb-12">
          Powerful Features
        </h2>
        
        <div className="grid grid-cols-1 md:grid-cols-2 gap-8">
          {[
            {
              title: 'Resume Parsing',
              desc: 'Extract skills, experience, education, and projects automatically'
            },
            {
              title: 'ATS Score Engine',
              desc: 'Calculate comprehensive ATS compatibility score (0-100)'
            },
            {
              title: 'Skill Matching',
              desc: 'Compare your skills with job description requirements'
            },
            {
              title: 'Smart Recommendations',
              desc: 'Get actionable suggestions to improve your resume'
            },
            {
              title: 'Resume Builder',
              desc: 'Create ATS-friendly resume with professional templates'
            },
            {
              title: 'PDF Download',
              desc: 'Download analysis report and optimized resume'
            }
          ].map((feature, i) => (
            <div key={i} className="bg-white dark:bg-slate-800 rounded-lg p-8 shadow-sm border border-slate-200 dark:border-slate-700 hover:shadow-md transition-shadow">
              <h3 className="text-xl font-semibold text-slate-900 dark:text-white mb-3">
                {feature.title}
              </h3>
              <p className="text-slate-600 dark:text-slate-400">
                {feature.desc}
              </p>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
