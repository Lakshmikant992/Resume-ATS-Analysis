interface AtsScoreMeterProps {
  score: number
}

export default function AtsScoreMeter({ score }: AtsScoreMeterProps) {
  const getScoreColor = (score: number) => {
    if (score >= 90) return 'from-green-500 to-emerald-500'
    if (score >= 75) return 'from-blue-500 to-cyan-500'
    if (score >= 50) return 'from-yellow-500 to-orange-500'
    return 'from-red-500 to-pink-500'
  }

  const getScoreLabel = (score: number) => {
    if (score >= 90) return 'Excellent'
    if (score >= 75) return 'Good'
    if (score >= 50) return 'Average'
    return 'Needs Improvement'
  }

  const circumference = 2 * Math.PI * 45
  const offset = circumference - (score / 100) * circumference

  return (
    <div className="flex flex-col items-center justify-center py-8">
      <div className="relative w-40 h-40 flex items-center justify-center">
        {/* Background Circle */}
        <svg className="absolute w-full h-full transform -rotate-90" viewBox="0 0 100 100">
          <circle
            cx="50"
            cy="50"
            r="45"
            fill="none"
            stroke="#e2e8f0"
            strokeWidth="8"
            className="dark:stroke-slate-700"
          />
          {/* Progress Circle */}
          <circle
            cx="50"
            cy="50"
            r="45"
            fill="none"
            stroke="url(#gradient)"
            strokeWidth="8"
            strokeDasharray={circumference}
            strokeDashoffset={offset}
            strokeLinecap="round"
            className="transition-all duration-500"
          />
          <defs>
            <linearGradient id="gradient" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stopColor={score >= 90 ? '#22c55e' : score >= 75 ? '#3b82f6' : score >= 50 ? '#eab308' : '#ef4444'} />
              <stop offset="100%" stopColor={score >= 90 ? '#10b981' : score >= 75 ? '#06b6d4' : score >= 50 ? '#f59e0b' : '#ec4899'} />
            </linearGradient>
          </defs>
        </svg>

        {/* Inner Content */}
        <div className="absolute inset-0 flex flex-col items-center justify-center">
          <div className={`text-5xl font-bold text-transparent bg-clip-text bg-gradient-to-r ${getScoreColor(score)}`}>
            {Math.round(score)}
          </div>
          <div className="text-sm text-slate-600 dark:text-slate-400 mt-1">
            {getScoreLabel(score)}
          </div>
        </div>
      </div>

      {/* Legend */}
      <div className="mt-8 text-center space-y-2">
        <p className="text-slate-600 dark:text-slate-400 text-sm">
          90-100: Excellent | 75-89: Good | 50-74: Average | Below 50: Needs Improvement
        </p>
      </div>
    </div>
  )
}
