package com.examportal.resultservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "result_analytics")
@Data
@NoArgsConstructor
public class ResultAnalytics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull(message = "Exam ID is required")
    @Column(name = "exam_id")
    private Long examId;
    
    @Column(name = "total_attempts")
    private Integer totalAttempts;
    
    @Column(name = "average_score")
    private Double averageScore;
    
    @Column(name = "highest_score")
    private Integer highestScore;
    
    @Column(name = "lowest_score")
    private Integer lowestScore;
    
    @Column(name = "pass_count")
    private Integer passCount;
    
    @Column(name = "fail_count")
    private Integer failCount;
    
    @Column(name = "pass_percentage")
    private Double passPercentage;
    
    @Column(name = "average_time_minutes")
    private Double averageTimeMinutes;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public ResultAnalytics(Long examId) {
        this.examId = examId;
        this.totalAttempts = 0;
        this.averageScore = 0.0;
        this.highestScore = 0;
        this.lowestScore = 0;
        this.passCount = 0;
        this.failCount = 0;
        this.passPercentage = 0.0;
        this.averageTimeMinutes = 0.0;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
