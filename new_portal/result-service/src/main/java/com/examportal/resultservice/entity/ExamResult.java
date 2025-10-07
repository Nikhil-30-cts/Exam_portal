package com.examportal.resultservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "exam_results")
@Data
@NoArgsConstructor
public class ExamResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Session ID is required")
    @Column(name = "session_id")
    private Long sessionId;
    
    @NotNull(message = "Exam ID is required")
    @Column(name = "exam_id")
    private Long examId;
    
    @NotNull(message = "User ID is required")
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "total_questions")
    private Integer totalQuestions;
    
    @Column(name = "answered_questions")
    private Integer answeredQuestions;
    
    @Column(name = "correct_answers")
    private Integer correctAnswers;
    
    @Column(name = "wrong_answers")
    private Integer wrongAnswers;
    
    @Column(name = "total_marks")
    private Integer totalMarks;
    
    @Column(name = "obtained_marks")
    private Integer obtainedMarks;
    
    @Column(name = "percentage")
    private Double percentage;
    
    @Enumerated(EnumType.STRING)
    private Grade grade;
    
    @Column(name = "time_taken_minutes")
    private Integer timeTakenMinutes;
    
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public ExamResult(Long sessionId, Long examId, Long userId) {
        this.sessionId = sessionId;
        this.examId = examId;
        this.userId = userId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
