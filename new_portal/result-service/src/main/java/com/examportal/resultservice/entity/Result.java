package com.examportal.resultservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@Data
@NoArgsConstructor
public class Result {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(name = "exam_id", nullable = false)
    private Long examId;
    
    @Column(name = "session_id")
    private String sessionId;
    
    @Column(name = "score")
    private Integer score;
    
    @Column(name = "total_marks")
    private Integer totalMarks;
    
    @Column(name = "percentage")
    private Double percentage;
    
    @Column(name = "status")
    private String status = "COMPLETED";
    
    @Column(name = "passing_status")
    private String passingStatus; // "PASS", "FAIL", "PENDING"
    
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt = LocalDateTime.now();

    public Result(Long userId, Long examId, String sessionId, Integer score, Integer totalMarks) {
        this.userId = userId;
        this.examId = examId;
        this.sessionId = sessionId;
        this.score = score;
        this.totalMarks = totalMarks;
        this.percentage = totalMarks > 0 ? (score * 100.0) / totalMarks : 0.0;
    }
    
    // Constructor for JSON deserialization
    public Result(Long userId, Long examId, String sessionId, Integer score, Integer totalMarks, Double percentage, String status) {
        this.userId = userId;
        this.examId = examId;
        this.sessionId = sessionId;
        this.score = score;
        this.totalMarks = totalMarks;
        this.percentage = percentage != null ? percentage : (totalMarks > 0 ? (score * 100.0) / totalMarks : 0.0);
        this.status = status != null ? status : "COMPLETED";
    }
    
    @PrePersist
    @PreUpdate
    public void calculatePercentage() {
        // Update percentage if score or totalMarks changed
        if (this.totalMarks != null && this.totalMarks > 0 && this.score != null) {
            this.percentage = (this.score * 100.0) / this.totalMarks;
        }
    }
}