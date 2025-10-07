import React, { useState, useEffect } from 'react'
import { examAPI, questionAPI } from '../services/api'
import { useAuth } from '../context/AuthContext'

const SimpleExamManager = () => {
  const { user } = useAuth()
  const [exams, setExams] = useState([])
  const [selectedExam, setSelectedExam] = useState(null)
  const [questions, setQuestions] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    fetchExams()
  }, [])

  const fetchExams = async () => {
    try {
      setLoading(true)
      setError(null)
      const response = await examAPI.getAllExams()
      setExams(response.data || [])
    } catch (error) {
      console.error('Error fetching exams:', error)
      setError('Failed to load exams: ' + (error.response?.data?.message || error.message))
    } finally {
      setLoading(false)
    }
  }

  const fetchQuestions = async (examId) => {
    try {
      const response = await questionAPI.getQuestionsByExam(examId)
      setQuestions(response.data || [])
    } catch (error) {
      console.error('Error fetching questions:', error)
      setError('Failed to load questions: ' + (error.response?.data?.message || error.message))
    }
  }

  const handleExamSelect = (exam) => {
    setSelectedExam(exam)
    fetchQuestions(exam.id)
  }

  if (loading) {
    return (
      <div className="container">
        <h1>Exam Manager</h1>
        <div className="card">
          <p>Loading exams...</p>
        </div>
      </div>
    )
  }

  if (error) {
    return (
      <div className="container">
        <h1>Exam Manager</h1>
        <div className="alert alert-danger">
          <h3>Error</h3>
          <p>{error}</p>
          <button className="btn btn-primary" onClick={fetchExams}>
            Retry
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="container">
      <h1>Exam Manager</h1>
      
      <div className="card">
        <h3>Select an Exam</h3>
        <div className="form-group">
          <select
            className="form-control"
            value={selectedExam?.id || ''}
            onChange={(e) => {
              const exam = exams.find(ex => ex.id === parseInt(e.target.value))
              if (exam) handleExamSelect(exam)
            }}
          >
            <option value="">Select an Exam</option>
            {exams.map(exam => (
              <option key={exam.id} value={exam.id}>
                {exam.title} ({exam.status || 'DRAFT'})
              </option>
            ))}
          </select>
        </div>

        {exams.length === 0 && (
          <p className="text-muted">No exams found. Create an exam first.</p>
        )}
      </div>

      {selectedExam && (
        <div className="card">
          <h3>{selectedExam.title}</h3>
          <p><strong>Description:</strong> {selectedExam.description}</p>
          <p><strong>Duration:</strong> {selectedExam.durationMinutes || selectedExam.duration} minutes</p>
          <p><strong>Status:</strong> <span className="chip chip-primary">{selectedExam.status}</span></p>
          <p><strong>Questions:</strong> {questions.length}</p>
        </div>
      )}

      {selectedExam && questions.length > 0 && (
        <div className="card">
          <h3>Questions ({questions.length})</h3>
          <div className="responsive-table">
            <table className="table">
              <thead>
                <tr>
                  <th>Question</th>
                  <th>Difficulty</th>
                  <th>Marks</th>
                </tr>
              </thead>
              <tbody>
                {questions.map((question, index) => (
                  <tr key={question.id || index}>
                    <td>{question.questionText}</td>
                    <td>
                      <span className="chip chip-primary">
                        {question.difficultyLevel || 'EASY'}
                      </span>
                    </td>
                    <td>{question.marks || 1}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {selectedExam && questions.length === 0 && (
        <div className="card">
          <p className="text-muted">No questions found for this exam.</p>
        </div>
      )}
    </div>
  )
}

export default SimpleExamManager