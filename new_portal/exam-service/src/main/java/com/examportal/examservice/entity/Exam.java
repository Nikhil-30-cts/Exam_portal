package com.examportal.examservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "exams")
@Data
public class Exam {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    private Integer durationMinutes;
    
    private Integer totalMarks;
    
    private Integer passingMarks;
    
    private Integer maxAttempts;
    
    @Enumerated(EnumType.STRING)
    private ExamStatus status;
    
    @Column(name = "created_by")
    private Long createdBy;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "start_time")
    private LocalDateTime startTime;
    
    @Column(name = "end_time")
    private LocalDateTime endTime;
    
    public Exam() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = ExamStatus.DRAFT;
    }
    
    public Exam(String title, String description, Integer durationMinutes, 
                Integer totalMarks, Integer passingMarks, Integer maxAttempts, Long createdBy) {
        this();
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.totalMarks = totalMarks;
        this.passingMarks = passingMarks;
        this.maxAttempts = maxAttempts;
        this.createdBy = createdBy;
    }
    
    // Custom getter for backward compatibility
    public Integer getDuration() {
        return durationMinutes;
    }
    
    // Custom setter for backward compatibility
    public void setDuration(Integer duration) {
        this.durationMinutes = duration;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
