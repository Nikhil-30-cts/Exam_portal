import React, { useState, useEffect } from 'react';
import { resultAPI, examAPI, userAPI } from '../services/api';

const VisualAnalytics = () => {
  const [data, setData] = useState({
    students: [],
    exams: [],
    results: []
  });
  const [selectedStudent, setSelectedStudent] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      setLoading(true);
      
      const [usersRes, examsRes, resultsRes] = await Promise.all([
        userAPI.getAllUsers(),
        examAPI.getAllExams(),
        resultAPI.getAllResults()
      ]);
      
      const students = usersRes.data.filter(user => user.role === 'STUDENT');
      const exams = examsRes.data || [];
      const results = resultsRes.data || [];

      setData({ students, exams, results });
    } catch (error) {
      console.error('Error fetching data:', error);
    } finally {
      setLoading(false);
    }
  };

  const getStudentPerformance = (studentId) => {
    const studentResults = data.results.filter(result => 
      result.userId.toString() === studentId && result.score !== null
    );
    
    return data.exams.map(exam => {
      const result = studentResults.find(r => r.examId === exam.id);
      return {
        examTitle: exam.title,
        score: result ? result.score : 0,
        totalMarks: result ? result.totalMarks : (exam.totalMarks || 100),
        attempted: !!result
      };
    });
  };

  const BarChart = ({ performance }) => {
    return (
      <div className="bar-chart">
        <div className="x-axis-line"></div>
        <div className="y-axis-line"></div>
        <div className="chart-container">
          {performance.map((item, index) => {
            const percentage = item.attempted ? Math.min(Math.round((item.score / item.totalMarks) * 100), 100) : 0;
            return (
              <div key={index} className="bar-item">
                <div className="bar-wrapper">
                  {item.attempted ? (
                    <div 
                      className="bar attempted"
                      style={{ 
                        height: `${Math.max((percentage / 100) * 200, 10)}px`,
                        backgroundColor: item.score >= (item.totalMarks * 0.5) ? '#22c55e' : '#ef4444'
                      }}
                    >
                      <span className="score-label">{percentage}%</span>
                    </div>
                  ) : (
                    <div className="not-attempted-label">N/A</div>
                  )}
                </div>
                <div className="exam-label">{item.examTitle}</div>
              </div>
            );
          })}
        </div>
        <div className="y-axis">
          <div className="y-label">Percentage  </div>
          {[0, 25, 50, 75, 100].map(value => (
            <div key={value} className="y-tick" style={{ bottom: `${(value / 100) * 200}px` }}>
              {value}%
            </div>
          ))}
        </div>
      </div>
    );
  };

  if (loading) {
    return <div className="loading">Loading dashboard...</div>;
  }

  const selectedStudentData = data.students.find(s => s.id.toString() === selectedStudent);
  const performance = selectedStudent ? getStudentPerformance(selectedStudent) : [];

  return (
    <div className="visual-dashboard">
      <h2>Student Performance Dashboard</h2>
      
      <div className="student-selector">
        <label htmlFor="student-select">Select Student:</label>
        <select 
          id="student-select"
          value={selectedStudent} 
          onChange={(e) => setSelectedStudent(e.target.value)}
          className="student-select"
        >
          <option value="">Choose a student</option>
          {data.students.map((student) => (
            <option key={student.id} value={student.id}>
              {student.username}
            </option>
          ))}
        </select>
      </div>

      {selectedStudent && selectedStudentData ? (
        <div className="performance-section">
          <h3>Performance for {selectedStudentData.username}</h3>
          
          {performance.length === 0 ? (
            <div className="no-data">

              <p>No exams available to display.</p>
            </div>
          ) : (
            <div className="chart-section">
              <BarChart performance={performance} />
              
              <div className="legend">
                <div className="legend-item">
                  <div className="legend-color" style={{ backgroundColor: '#22c55e' }}></div>
                  <span>Passed</span>
                </div>
                <div className="legend-item">
                  <div className="legend-color" style={{ backgroundColor: '#ef4444' }}></div>
                  <span>Failed</span>
                </div>
                <div className="legend-item">
                  <div className="legend-color" style={{ backgroundColor: '#e5e7eb' }}></div>
                  <span>Not Attempted</span>
                </div>
              </div>
            </div>
          )}
        </div>
      ) : (
        <div className="select-student-message">

          <p>Please select a student to view their performance.</p>
        </div>
      )}

      <style jsx>{`
        .visual-dashboard {
          width: 100%;
          padding: 0;
          margin: 0;
        }

        .loading {
          text-align: center;
          padding: 40px;
          font-size: 18px;
        }

        .student-selector {
          margin: 20px 0;
          display: flex;
          align-items: center;
          gap: 12px;
          flex-wrap: wrap;
        }

        .student-selector label {
          font-weight: 500;
          color: var(--text);
        }

        .student-select {
          padding: 8px 12px;
          border: 1px solid var(--border);
          border-radius: 6px;
          background: var(--surface);
          color: var(--text);
          font-size: 14px;
          min-width: 200px;
        }

        .student-select:focus {
          outline: none;
          border-color: var(--primary);
        }

        .performance-section {
          margin-top: 30px;
        }

        .performance-section h3 {
          margin-bottom: 20px;
          color: var(--text);
        }

        .chart-section {
          background: var(--surface);
          border: 1px solid var(--border);
          border-radius: 12px;
          padding: 20px;
          position: relative;
          width: 100%;
          box-sizing: border-box;
        }

        .bar-chart {
          display: flex;
          align-items: flex-end;
          position: relative;
          min-height: 320px;
          width: 100%;
          overflow-x: auto;
        }

        .chart-container {
          display: flex;
          align-items: flex-end;
          gap: 20px;
          flex: 1;
          padding-left: 60px;
          padding-bottom: 60px;
          min-width: fit-content;
        }

        .bar-item {
          display: flex;
          flex-direction: column;
          align-items: center;
          min-width: 80px;
          position: relative;
        }

        .bar-wrapper {
          display: flex;
          align-items: flex-end;
          height: 200px;
          margin-bottom: 10px;
        }

        .bar {
          width: 40px;
          min-height: 5px;
          border-radius: 4px 4px 0 0;
          position: relative;
          transition: all 0.3s ease;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .bar:hover {
          opacity: 0.8;
          transform: translateY(-2px);
        }

        .score-label {
          font-size: 12px;
          font-weight: 600;
          color: white;
          text-shadow: 1px 1px 1px rgba(0,0,0,0.5);
        }

        .not-attempted-label {
          font-size: 12px;
          font-weight: 600;
          color: var(--text-secondary);
          padding: 5px;
        }

        .exam-label {
          font-size: 12px;
          text-align: center;
          color: var(--text);
          max-width: 80px;
          word-wrap: break-word;
          line-height: 1.2;
          position: absolute;
          bottom: -35px;
          left: 50%;
          transform: translateX(-50%);
        }

        .y-axis {
          position: absolute;
          left: 0px;
          bottom: 60px;
          height: 200px;
          width: 50px;
        }

        .y-label {
          position: absolute;
          left: -20px;
          top: 100px;
          font-size: 14px;
          font-weight: 500;
          color: var(--text);
          transform: rotate(-90deg);
          transform-origin: center;
        }

        .x-axis-line {
          position: absolute;
          left: 60px;
          right: 0;
          bottom: 60px;
          height: 1px;
          background: var(--border);
        }

        .y-axis-line {
          position: absolute;
          left: 60px;
          bottom: 60px;
          height: 200px;
          width: 1px;
          background: var(--border);
        }

        .y-tick {
          position: absolute;
          left: 30px;
          font-size: 12px;
          color: var(--text-secondary);
          transform: translateY(6px);
        }

        .y-tick::before {
          content: '';
          position: absolute;
          right: 10px;
          top: 6px;
          width: 5px;
          height: 1px;
          background: var(--border);
        }

        .y-tick::after {
          content: '';
          position: absolute;
          right: -30px;
          top: 6px;
          width: calc(100vw - 120px);
          height: 1px;
          background: var(--border);
          opacity: 0.3;
        }

        .y-tick::after {
          content: '';
          position: absolute;
          right: -30px;
          top: 6px;
          width: calc(100vw - 120px);
          height: 1px;
          background: var(--border);
          opacity: 0.3;
        }

        .legend {
          display: flex;
          justify-content: center;
          gap: 20px;
          margin-top: 20px;
          padding-top: 20px;
          border-top: 1px solid var(--border);
        }

        .legend-item {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
        }

        .legend-color {
          width: 16px;
          height: 16px;
          border-radius: 3px;
        }

        .no-data, .select-student-message {
          text-align: center;
          padding: 40px;
          background: var(--surface);
          border-radius: 12px;
          border: 1px solid var(--border);
        }

        .no-data-icon, .message-icon {
          font-size: 48px;
          margin-bottom: 16px;
        }

        @media (max-width: 768px) {
          .visual-dashboard {
            padding: 10px;
          }

          .student-selector {
            flex-direction: column;
            align-items: stretch;
            gap: 8px;
          }

          .student-select {
            min-width: auto;
            width: 100%;
          }

          .chart-section {
            padding: 15px;
          }

          .chart-container {
            gap: 8px;
            padding-left: 35px;
            padding-bottom: 25px;
          }

          .bar-item {
            min-width: 50px;
          }

          .bar {
            width: 25px;
          }

          .exam-label {
            font-size: 10px;
            max-width: 100px;
          }

          .legend {
            flex-wrap: wrap;
            justify-content: center;
            gap: 15px;
          }

          .y-axis {
            width: 30px;
          }

          .y-tick {
            left: 15px;
            font-size: 10px;
          }
        }
      `}</style>
    </div>
  );
};

export default VisualAnalytics;