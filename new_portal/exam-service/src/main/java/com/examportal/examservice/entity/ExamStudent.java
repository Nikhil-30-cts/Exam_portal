package com.examportal.examservice.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "exam_students")
@Data
@NoArgsConstructor
public class ExamStudent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "exam_id")
    private Long examId;
    
    @Column(name = "student_id")
    private Long studentId;
    
    @Column(name = "published_at")
    private LocalDateTime publishedAt;
    
    public ExamStudent(Long examId, Long studentId) {
        this.examId = examId;
        this.studentId = studentId;
        this.publishedAt = LocalDateTime.now();
    }
}