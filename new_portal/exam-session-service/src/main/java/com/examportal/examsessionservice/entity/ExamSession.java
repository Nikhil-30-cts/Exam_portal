package com.examportal.examsessionservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "exam_sessions")
@Data
@NoArgsConstructor
public class ExamSession {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Exam ID is required")
    @Column(name = "exam_id")
    private Long examId;
    
    @NotNull(message = "User ID is required")
    @Column(name = "user_id")
    private Long userId;
    
    @Enumerated(EnumType.STRING)
    private SessionStatus status;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    @Column(name = "submitted_time")
    private LocalDateTime submittedTime;
    
    @Column(name = "time_remaining_seconds")
    private Integer timeRemainingSeconds;
    
    @Column(name = "total_questions")
    private Integer totalQuestions;
    
    @Column(name = "answered_questions")
    private Integer answeredQuestions;
    
    @Column(name = "current_question_index")
    private Integer currentQuestionIndex;
    
    // Store answers as JSON
    @Column(name = "answers", columnDefinition = "TEXT")
    private String answers;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public ExamSession() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = SessionStatus.NOT_STARTED;
        this.answeredQuestions = 0;
        this.currentQuestionIndex = 0;
    }
    
    public ExamSession(Long examId, Long userId, Integer timeRemainingSeconds, Integer totalQuestions) {
        this();
        this.examId = examId;
        this.userId = userId;
        this.timeRemainingSeconds = timeRemainingSeconds;
        this.totalQuestions = totalQuestions;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
