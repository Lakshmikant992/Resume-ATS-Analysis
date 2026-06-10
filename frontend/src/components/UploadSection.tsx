import { Upload, File, AlertCircle } from 'lucide-react'
import { useState } from 'react'
import axios from 'axios'

interface UploadSectionProps {
  onUploadComplete: (data: any) => void
}

export default function UploadSection({ onUploadComplete }: UploadSectionProps) {
  const [dragActive, setDragActive] = useState(false)
  const [uploading, setUploading] = useState(false)
  const [error, setError] = useState('')
  const [fileName, setFileName] = useState('')

  const handleDrag = (e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    setDragActive(e.type === 'dragenter' || e.type === 'dragover')
  }

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault()
    e.stopPropagation()
    setDragActive(false)
    
    const files = e.dataTransfer.files
    if (files && files.length > 0) {
      handleFile(files[0])
    }
  }

  const handleFileInput = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files.length > 0) {
      handleFile(e.target.files[0])
    }
  }

  const handleFile = async (file: File) => {
    setError('')
    const allowedTypes = ['application/pdf', 'application/vnd.openxmlformats-officedocument.wordprocessingml.document']
    
    if (!allowedTypes.includes(file.type)) {
      setError('Please upload a PDF or DOCX file')
      return
    }

    if (file.size > 10 * 1024 * 1024) {
      setError('File size must be less than 10MB')
      return
    }

    setFileName(file.name)
    uploadFile(file)
  }

  const uploadFile = async (file: File) => {
    setUploading(true)
    try {
      const formData = new FormData()
      formData.append('file', file)

      const response = await axios.post('/api/resume/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      })

      onUploadComplete(response.data)
    } catch (err) {
      setError('Failed to upload resume. Please try again.')
      console.error(err)
    } finally {
      setUploading(false)
    }
  }

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-16">
      <div className="space-y-8">
        {/* Title */}
        <div className="text-center">
          <h2 className="text-4xl font-bold text-slate-900 dark:text-white mb-4">
            Upload Your Resume
          </h2>
          <p className="text-lg text-slate-600 dark:text-slate-400">
            Upload your resume to get started with ATS analysis
          </p>
        </div>

        {/* Upload Area */}
        <div
          onDragEnter={handleDrag}
          onDragLeave={handleDrag}
          onDragOver={handleDrag}
          onDrop={handleDrop}
          className={`border-2 border-dashed rounded-lg p-12 text-center transition-colors ${
            dragActive
              ? 'border-blue-500 bg-blue-50 dark:bg-blue-900/20'
              : 'border-slate-300 dark:border-slate-600 bg-slate-50 dark:bg-slate-800'
          }`}
        >
          <Upload className="mx-auto mb-4 text-slate-400" size={48} />
          <h3 className="text-xl font-semibold text-slate-900 dark:text-white mb-2">
            Drag and drop your resume
          </h3>
          <p className="text-slate-600 dark:text-slate-400 mb-4">
            or click to browse
          </p>
          
          <input
            type="file"
            onChange={handleFileInput}
            accept=".pdf,.docx"
            disabled={uploading}
            className="hidden"
            id="fileInput"
          />
          <label htmlFor="fileInput">
            <button
              onClick={() => document.getElementById('fileInput')?.click()}
              disabled={uploading}
              className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded-lg font-semibold transition-colors disabled:opacity-50"
            >
              {uploading ? 'Uploading...' : 'Choose File'}
            </button>
          </label>

          <p className="text-sm text-slate-500 dark:text-slate-400 mt-4">
            Supported formats: PDF, DOCX (Max 10MB)
          </p>
        </div>

        {/* File Info */}
        {fileName && (
          <div className="flex items-center gap-3 p-4 bg-green-50 dark:bg-green-900/20 border border-green-200 dark:border-green-800 rounded-lg">
            <File className="text-green-600 dark:text-green-400" size={24} />
            <div className="flex-1">
              <p className="font-semibold text-green-900 dark:text-green-100">{fileName}</p>
              <p className="text-sm text-green-700 dark:text-green-300">
                {uploading ? 'Uploading...' : 'Ready to upload'}
              </p>
            </div>
          </div>
        )}

        {/* Error Message */}
        {error && (
          <div className="flex items-center gap-3 p-4 bg-red-50 dark:bg-red-900/20 border border-red-200 dark:border-red-800 rounded-lg">
            <AlertCircle className="text-red-600 dark:text-red-400" size={24} />
            <p className="text-red-900 dark:text-red-100">{error}</p>
          </div>
        )}

        {/* Info Box */}
        <div className="bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800 rounded-lg p-6">
          <h4 className="font-semibold text-blue-900 dark:text-blue-100 mb-3">
            What happens next?
          </h4>
          <ul className="text-blue-800 dark:text-blue-200 space-y-2 text-sm">
            <li>✓ Your resume will be parsed and analyzed</li>
            <li>✓ We extract skills, experience, and education</li>
            <li>✓ You can compare with job descriptions</li>
            <li>✓ Get ATS score and recommendations</li>
          </ul>
        </div>
      </div>
    </div>
  )
}
