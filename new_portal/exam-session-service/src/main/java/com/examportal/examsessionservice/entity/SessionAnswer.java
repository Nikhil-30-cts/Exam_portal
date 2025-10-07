package com.examportal.examsessionservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "session_answers")
@Data
@NoArgsConstructor
public class SessionAnswer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Session ID is required")
    @Column(name = "session_id")
    private Long sessionId;
    
    @NotNull(message = "Question ID is required")
    @Column(name = "question_id")
    private Long questionId;
    
    @Column(name = "answer_text", columnDefinition = "TEXT")
    private String answerText;
    
    @Column(name = "is_correct")
    private Boolean isCorrect;
    
    @Column(name = "marks_obtained")
    private Integer marksObtained;
    
    @Column(name = "time_taken_seconds")
    private Integer timeTakenSeconds;
    
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public SessionAnswer() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.answeredAt = LocalDateTime.now();
    }
    
    public SessionAnswer(Long sessionId, Long questionId, String answerText) {
        this();
        this.sessionId = sessionId;
        this.questionId = questionId;
        this.answerText = answerText;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
