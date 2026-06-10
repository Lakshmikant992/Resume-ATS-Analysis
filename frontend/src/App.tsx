import { useState } from 'react'
import Header from './components/Header'
import Hero from './components/Hero'
import UploadSection from './components/UploadSection'
import Dashboard from './components/Dashboard'
import ResumeBuilder from './components/ResumeBuilder'
import Footer from './components/Footer'

type AppView = 'home' | 'upload' | 'dashboard' | 'builder'

function App() {
  const [currentView, setCurrentView] = useState<AppView>('home')
  const [resumeData, setResumeData] = useState<any>(null)
  const [jobDescription, setJobDescription] = useState<any>(null)
  const [atsReport, setAtsReport] = useState<any>(null)

  const handleUploadComplete = (data: any) => {
    setResumeData(data)
    setCurrentView('dashboard')
  }

  const handleJobDescriptionUpload = (data: any) => {
    setJobDescription(data)
  }

  const handleAnalysisComplete = (report: any) => {
    setAtsReport(report)
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50 to-slate-50 dark:from-slate-900 dark:via-slate-800 dark:to-slate-900">
      <Header currentView={currentView} setCurrentView={setCurrentView} />
      
      <main>
        {currentView === 'home' && (
          <>
            <Hero setCurrentView={setCurrentView} />
          </>
        )}
        
        {currentView === 'upload' && (
          <UploadSection onUploadComplete={handleUploadComplete} />
        )}
        
        {currentView === 'dashboard' && resumeData && (
          <Dashboard 
            resumeData={resumeData} 
            jobDescription={jobDescription}
            onJobDescriptionUpload={handleJobDescriptionUpload}
            onAnalysisComplete={handleAnalysisComplete}
            atsReport={atsReport}
            setCurrentView={setCurrentView}
          />
        )}
        
        {currentView === 'builder' && resumeData && (
          <ResumeBuilder resumeData={resumeData} atsReport={atsReport} />
        )}
      </main>
      
      <Footer />
    </div>
  )
}

export default App
