import { Upload, AlertCircle } from 'lucide-react'
import { useState } from 'react'
import axios from 'axios'

interface JobDescriptionUploadProps {
  onUpload: (data: any) => void
  onAnalysisComplete: (report: any) => void
  resumeId?: number
}

export default function JobDescriptionUpload({
  onUpload,
  onAnalysisComplete,
  resumeId
}: JobDescriptionUploadProps) {
  const [jdText, setJdText] = useState('')
  const [uploading, setUploading] = useState(false)
  const [error, setError] = useState('')

  const handleUploadJD = async () => {
    if (!jdText.trim()) {
      setError('Please enter a job description')
      return
    }

    if (!resumeId) {
      setError('Please upload a resume first')
      return
    }

    setError('')
    setUploading(true)

    try {
      // Upload Job Description
      const jdResponse = await axios.post('/api/job/upload', {
        title: 'Job Description',
        description: jdText
      })

      onUpload(jdResponse.data)

      // Analyze ATS
      const analysisResponse = await axios.post('/api/ats/analyze', {
        resumeId: resumeId,
        jobDescriptionId: jdResponse.data.id
      })

      onAnalysisComplete(analysisResponse.data)
      setJdText('')
    } catch (err) {
      setError('Failed to analyze job description. Please try again.')
      console.error(err)
    } finally {
      setUploading(false)
    }
  }

  return (
    <div className="bg-white dark:bg-slate-800 rounded-lg shadow-sm border border-slate-200 dark:border-slate-700 p-8 sticky top-20">
      <h3 className="text-xl font-bold text-slate-900 dark:text-white mb-4 flex items-center gap-2">
        <Upload size={24} className="text-blue-600" />
        Job Description
      </h3>

      <div className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
            Paste Job Description
          </label>
          <textarea
            value={jdText}
            onChange={(e) => setJdText(e.target.value)}
            placeholder="Paste the job description here..."
            rows={8}
            className="w-full px-4 py-3 border border-slate-300 dark:border-slate-600 rounded-lg bg-white dark:bg-slate-700 text-slate-900 dark:text-white placeholder-slate-400 dark:placeholder-slate-500 focus:outline-none focus:ring-2 focus:ring-blue-500 resize-none"
          />
        </div>

        {error && (
          <div className="flex items-start gap-3 p-3 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg">
            <AlertCircle className="text-red-600 dark:text-red-400 flex-shrink-0 mt-0.5" size={20} />
            <p className="text-sm text-red-800 dark:text-red-200">{error}</p>
          </div>
        )}

        <button
          onClick={handleUploadJD}
          disabled={uploading || !jdText.trim()}
          className="w-full bg-gradient-to-r from-green-600 to-emerald-600 hover:from-green-700 hover:to-emerald-700 text-white py-3 rounded-lg font-semibold transition-all disabled:opacity-50 disabled:cursor-not-allowed"
        >
          {uploading ? 'Analyzing...' : 'Analyze Resume vs JD'}
        </button>

        <p className="text-xs text-slate-500 dark:text-slate-400 text-center">
          We'll compare your resume with this job description
        </p>
      </div>
    </div>
  )
}
