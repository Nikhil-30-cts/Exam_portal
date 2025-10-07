package com.examportal.questionservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "questions")
@Data
@NoArgsConstructor
public class Question {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Question text is required")
    @Column(columnDefinition = "TEXT")
    private String questionText;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Question type is required")
    private QuestionType questionType;
    
    @Enumerated(EnumType.STRING)
    @NotNull(message = "Difficulty level is required")
    private DifficultyLevel difficultyLevel;
    
    @NotNull(message = "Marks is required")
    @Positive(message = "Marks must be positive")
    private Integer marks;
    
    @Column(name = "exam_id")
    private Long examId;
    
    @Column(name = "created_by")
    private Long createdBy;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // For MCQ questions - store as comma-separated string
    @Column(name = "options", columnDefinition = "TEXT")
    private String options;
    
    @Column(name = "correct_answer")
    private String correctAnswer;
    
    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;
    

    
    public Question(String questionText, QuestionType questionType, DifficultyLevel difficultyLevel, 
                   Integer marks, Long examId, Long createdBy) {
        this.questionText = questionText;
        this.questionType = questionType;
        this.difficultyLevel = difficultyLevel;
        this.marks = marks;
        this.examId = examId;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Helper method to get options as array for frontend
    @JsonProperty("options")
    public String[] getOptionsArray() {
        if (options == null || options.isEmpty()) {
            return new String[0];
        }
        return options.split(",");
    }
    
    // Helper method to set options from array (used by frontend)
    public void setOptionsArray(String[] optionsArray) {
        if (optionsArray == null || optionsArray.length == 0) {
            this.options = "";
        } else {
            this.options = String.join(",", optionsArray);
        }
    }
    
    // Custom setter to handle both string and array inputs
    @JsonSetter("options")
    public void setOptionsFromJson(Object optionsInput) {
        if (optionsInput instanceof String) {
            this.options = (String) optionsInput;
        } else if (optionsInput instanceof String[]) {
            setOptionsArray((String[]) optionsInput);
        } else if (optionsInput instanceof java.util.List) {
            @SuppressWarnings("unchecked")
            java.util.List<String> optionsList = (java.util.List<String>) optionsInput;
            setOptionsArray(optionsList.toArray(new String[0]));
        } else {
            this.options = "";
        }
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
