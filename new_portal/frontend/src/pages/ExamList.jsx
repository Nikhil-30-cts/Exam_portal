import React, { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { examAPI, questionAPI } from '../services/api'
import { useAuth } from '../context/AuthContext'
import { useTheme } from '../context/ThemeContext'
import { useExamCompletion } from '../hooks/useExamCompletion'


const ExamList = () => {
  const { user } = useAuth()
  const { colors } = useTheme()
  const [exams, setExams] = useState([])
  const [loading, setLoading] = useState(true)
  const navigate = useNavigate()
  const { isExamCompleted, loading: completionLoading } = useExamCompletion(user?.id)

  useEffect(() => {
    if (user) {
      fetchExams()
    }
  }, [user])

  const fetchExams = async () => {
    try {
      setLoading(true)
      // For students, get only exams published to them; for teachers/admins, get all active exams
      const response = user?.role === 'STUDENT' 
        ? await examAPI.getActiveExamsForStudent(user.id)
        : await examAPI.getActiveExams()
      console.log('Active exams for user:', response.data)
      
      // Fetch updated marks for each exam
      const examsWithUpdatedMarks = await Promise.all(
        response.data.map(async (exam) => {
          try {
            // Get questions for this exam to calculate total marks
            const questionsResponse = await questionAPI.getQuestionsByExam(exam.id)
            const questions = questionsResponse.data || []
            
            // Calculate total marks from questions
            const calculatedTotalMarks = questions.reduce((sum, q) => sum + (q.marks || 0), 0)
            const calculatedPassingMarks = Math.ceil(calculatedTotalMarks / 2) // 50% of total marks
            
            console.log(`Exam ${exam.title}: Database total marks: ${exam.totalMarks}, Calculated: ${calculatedTotalMarks}`)
            
            return {
              ...exam,
              // Use calculated marks if they differ from database values
              totalMarks: calculatedTotalMarks > 0 ? calculatedTotalMarks : exam.totalMarks || 0,
              passingMarks: calculatedTotalMarks > 0 ? calculatedPassingMarks : exam.passingMarks || 0,
              questionCount: questions.length
            }
          } catch (error) {
            console.error(`Error fetching questions for exam ${exam.id}:`, error)
            // Return original exam data if questions can't be fetched
            return {
              ...exam,
              questionCount: 0
            }
          }
        })
      )
      
      setExams(examsWithUpdatedMarks)
    } catch (error) {
      console.error('Error fetching exams:', error)
      // Fallback logic
      try {
        if (user?.role === 'STUDENT') {
          // For students, try to get all exams and filter manually
          const allExams = await examAPI.getAllExams()
          const activeExams = allExams.data.filter(exam => exam.status === 'ACTIVE')
          setExams(activeExams)
        } else {
          // For teachers/admins, get all active exams
          const allExams = await examAPI.getAllExams()
          const activeExams = allExams.data.filter(exam => exam.status === 'ACTIVE')
          setExams(activeExams)
        }
      } catch (fallbackError) {
        console.error('Fallback error:', fallbackError)
      }
    } finally {
      setLoading(false)
    }
  }

  if (loading || completionLoading) {
    return (
      <div className="container">
        <div style={{ 
          display: 'flex', 
          justifyContent: 'center', 
          alignItems: 'center', 
          minHeight: '200px',
          flexDirection: 'column',
          gap: '20px'
        }}>
          <div style={{ 
            fontSize: '18px', 
            fontWeight: '500', 
            color: '#666' 
          }}>
Loading available exams...
          </div>
          <div style={{ 
            width: '40px', 
            height: '40px', 
            border: '4px solid #f3f3f3', 
            borderTop: '4px solid #007bff', 
            borderRadius: '50%', 
            animation: 'spin 1s linear infinite' 
          }}></div>
        </div>
      </div>
    )
  }

  return (
    <div className="container">
      <div style={{ 
        display: 'flex', 
        justifyContent: 'space-between', 
        alignItems: 'center', 
        marginBottom: '30px',
        padding: '20px 0',
        borderBottom: '2px solid #e9ecef'
      }}>
        <div>
          <h1 style={{ 
            fontSize: '32px', 
            fontWeight: '700', 
            color: '#2c3e50',
            margin: '0 0 8px 0'
          }}>
Available Exams
          </h1>
          <p style={{ 
            fontSize: '16px', 
            color: '#6c757d',
            margin: '0'
          }}>
            {exams.length} {exams.length === 1 ? 'exam' : 'exams'} ready to take
          </p>
        </div>
        <button 
          onClick={fetchExams}
          style={{
            background: colors.textMuted,
            color: colors.surface,
            border: 'none',
            padding: '10px 20px',
            borderRadius: '6px',
            fontSize: '14px',
            fontWeight: '500',
            cursor: 'pointer',
            transition: 'all 0.2s ease',
            display: 'flex',
            alignItems: 'center',
            gap: '8px'
          }}
          onMouseOver={(e) => e.target.style.background = colors.text}
          onMouseOut={(e) => e.target.style.background = colors.textMuted}
        >
Refresh
        </button>
      </div>
      
      {exams.length === 0 ? (
        <div style={{ 
          textAlign: 'center', 
          padding: '60px 20px',
          backgroundColor: colors.background,
          borderRadius: '12px',
          border: `2px dashed ${colors.border}`
        }}>

          <h3 style={{ color: colors.textMuted, marginBottom: '10px' }}>No Active Exams</h3>
          <p style={{ color: colors.textMuted }}>Check back later for new exams or contact your instructor.</p>
        </div>
      ) : (
        <div style={{
          display: 'grid',
          gridTemplateColumns: 'repeat(auto-fill, minmax(380px, 1fr))',
          gap: '24px',
          marginTop: '20px'
        }}>        {exams.map((exam) => {
          const completed = user?.role === 'STUDENT' && isExamCompleted(exam.id)
          
          return (
              <div 
                key={exam.id} 
                style={{ 
                  background: colors.surface,
                  border: `1px solid ${colors.border}`,
                  borderRadius: '12px',
                  padding: '20px',
                  boxShadow: `0 2px 8px ${colors.shadow}`,
                  transition: 'all 0.2s ease',
                  position: 'relative',
                  overflow: 'hidden',
                  display: 'flex',
                  flexDirection: 'column',
                  height: '100%'
                }}
                onMouseOver={(e) => {
                  e.currentTarget.style.transform = 'translateY(-1px)'
                  e.currentTarget.style.boxShadow = `0 4px 12px ${colors.shadow}`
                }}
                onMouseOut={(e) => {
                  e.currentTarget.style.transform = 'translateY(0)'
                  e.currentTarget.style.boxShadow = `0 2px 8px ${colors.shadow}`
                }}
              >
                {/* Status indicator */}
                <div style={{ 
                  position: 'absolute',
                  top: '16px',
                  right: '16px',
                  display: 'flex',
                  gap: '8px'
                }}>
                  <span style={{
                    backgroundColor: colors.textMuted,
                    color: colors.surface,
                    padding: '3px 10px',
                    borderRadius: '12px',
                    fontSize: '11px',
                    fontWeight: '500',
                    textTransform: 'uppercase',
                    letterSpacing: '0.5px'
                  }}>
                    {exam.status}
                  </span>
                  {completed && (
                    <span style={{
                      backgroundColor: colors.textMuted,
                      color: colors.surface,
                      padding: '3px 10px',
                      borderRadius: '12px',
                      fontSize: '11px',
                      fontWeight: '500'
                    }}>
COMPLETED
                    </span>
                  )}
                </div>

                <div style={{ flexGrow: 1 }}>
                  {/* Title */}
                  <h3 style={{ 
                    fontSize: '22px',
                    fontWeight: '700',
                    color: colors.text,
                    marginBottom: '12px',
                    marginTop: '8px',
                    lineHeight: '1.3'
                  }}>
                    {exam.title}
                  </h3>

                  {/* Description */}
                  <p style={{ 
                    color: colors.textMuted, 
                    marginBottom: '20px',
                    fontSize: '14px',
                    lineHeight: '1.5'
                  }}>
                    {exam.description}
                  </p>

                  {/* Exam stats */}
                  <div style={{
                    display: 'grid',
                    gridTemplateColumns: '1fr 1fr',
                    gap: '16px',
                    marginBottom: '20px'
                  }}>
                    <div style={{
                      backgroundColor: colors.background,
                      padding: '12px',
                      borderRadius: '6px',
                      textAlign: 'center'
                    }}>
                      <div style={{ fontSize: '18px', fontWeight: '600', color: colors.text }}>
{exam.durationMinutes || exam.duration}
                      </div>
                      <div style={{ fontSize: '11px', color: colors.textMuted, fontWeight: '500' }}>
                        MINUTES
                      </div>
                    </div>
                    <div style={{
                      backgroundColor: colors.background,
                      padding: '12px',
                      borderRadius: '6px',
                      textAlign: 'center'
                    }}>
                      <div style={{ fontSize: '18px', fontWeight: '600', color: colors.text }}>
{exam.questionCount || 0}
                      </div>
                      <div style={{ fontSize: '11px', color: colors.textMuted, fontWeight: '500' }}>
                        QUESTIONS
                      </div>
                    </div>
                  </div>

                  {/* Marks information */}
                  <div style={{
                    backgroundColor: colors.background,
                    padding: '14px',
                    borderRadius: '8px',
                    marginBottom: '16px',
                    border: `1px solid ${colors.border}`
                  }}>
                    <div style={{ 
                      display: 'flex', 
                      justifyContent: 'center',
                      alignItems: 'center',
                      marginBottom: '8px'
                    }}>
                      <span style={{ 
                        fontSize: '13px', 
                        fontWeight: '600', 
                        color: colors.text 
                      }}>
SCORING
                      </span>
                    </div>
                    <div style={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center'
                    }}>
                      <div>
                        <div style={{ fontSize: '16px', fontWeight: '600', color: colors.text }}>
                          {exam.totalMarks} <span style={{ fontSize: '11px', color: colors.textMuted }}>TOTAL MARKS</span>
                        </div>
                      </div>
                      <div style={{ fontSize: '16px', color: colors.textMuted }}></div>
                      <div>
                        <div style={{ fontSize: '16px', fontWeight: '600', color: colors.text }}>
                          {exam.passingMarks} <span style={{ fontSize: '11px', color: colors.textMuted }}>TO PASS</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
                
                {/* Action button */}
                {user?.role === 'STUDENT' && (
                  <button
                    style={{
                      width: '100%',
                      padding: '12px',
                      background: completed 
                        ? colors.textMuted 
                        : colors.text,
                      color: colors.surface,
                      border: 'none',
                      borderRadius: '8px',
                      fontSize: '14px',
                      fontWeight: '500',
                      cursor: completed ? 'not-allowed' : 'pointer',
                      transition: 'all 0.2s ease',
                      textTransform: 'uppercase',
                      letterSpacing: '0.5px'
                    }}
                    onClick={() => navigate(`/exam/${exam.id}`)}
                    disabled={completed}
                    onMouseOver={(e) => !completed && (e.target.style.background = colors.primary)}
                    onMouseOut={(e) => !completed && (e.target.style.background = colors.text)}
                  >
                    {completed ? 'COMPLETED' : 'START EXAM'}
                  </button>
                )}
              </div>
            )
          })}
        </div>
      )}
      
      <style jsx>{`
        @keyframes spin {
          0% { transform: rotate(0deg); }
          100% { transform: rotate(360deg); }
        }
        
        @media (max-width: 768px) {
          .container {
            padding: 0 16px;
          }
        }
      `}</style>
    </div>
  )
}

export default ExamList