package com.examportal.examservice.controller;

import com.examportal.examservice.entity.Exam;
import com.examportal.examservice.entity.ExamStatus;
import com.examportal.examservice.service.ExamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exams")
public class ExamController {
    
    @Autowired
    private ExamService examService;
    
    @GetMapping
    public ResponseEntity<List<Exam>> getAllExams() {
        List<Exam> exams = examService.getAllExams();
        return ResponseEntity.ok(exams);
    }
    
    @GetMapping("/paginated")
    public ResponseEntity<Page<Exam>> getAllExamsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Exam> exams = examService.getAllExams(pageable);
        return ResponseEntity.ok(exams);
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<Exam>> searchExams(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Exam> exams = examService.searchExams(title, pageable);
        return ResponseEntity.ok(exams);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Exam> getExamById(@PathVariable Long id) {
        Exam exam = examService.getExamById(id);
        return ResponseEntity.ok(exam);
    }
    
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> createExam(@RequestBody Exam exam) {
        try {
            Exam createdExam = examService.createExam(exam);
            return ResponseEntity.ok(createdExam);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<Exam> updateExam(@PathVariable Long id, @RequestBody Exam exam) {
        Exam updatedExam = examService.updateExam(id, exam);
        return ResponseEntity.ok(updatedExam);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> deleteExam(@PathVariable Long id) {
        try {
            examService.deleteExam(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/created-by/{createdBy}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<List<Exam>> getExamsByCreatedBy(@PathVariable Long createdBy) {
        List<Exam> exams = examService.getExamsByCreatedBy(createdBy);
        return ResponseEntity.ok(exams);
    }
    
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<List<Exam>> getExamsByStatus(@PathVariable ExamStatus status) {
        List<Exam> exams = examService.getExamsByStatus(status);
        return ResponseEntity.ok(exams);
    }
    
    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<Exam> publishExam(@PathVariable Long id) {
        Exam exam = examService.publishExam(id);
        return ResponseEntity.ok(exam);
    }
    
    @PutMapping("/{id}/publish-selective")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<Exam> publishExamToStudents(@PathVariable Long id, @RequestBody SelectivePublishRequest request) {
        Exam exam = examService.publishExamToStudents(id, request.getStudentIds());
        return ResponseEntity.ok(exam);
    }
    
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<Exam> activateExam(@PathVariable Long id) {
        Exam exam = examService.activateExam(id);
        return ResponseEntity.ok(exam);
    }
    
    @PutMapping("/{id}/unpublish")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<Exam> unpublishExam(@PathVariable Long id) {
        Exam exam = examService.unpublishExam(id);
        return ResponseEntity.ok(exam);
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<Exam>> getActiveExams() {
        List<Exam> exams = examService.getActiveExams();
        return ResponseEntity.ok(exams);
    }
    
    @GetMapping("/active/student/{studentId}")
    public ResponseEntity<List<Exam>> getActiveExamsForStudent(@PathVariable Long studentId) {
        List<Exam> exams = examService.getActiveExamsForStudent(studentId);
        return ResponseEntity.ok(exams);
    }
    
    @GetMapping("/upcoming")
    public ResponseEntity<List<Exam>> getUpcomingExams() {
        List<Exam> exams = examService.getUpcomingExams();
        return ResponseEntity.ok(exams);
    }
    
    @GetMapping("/completed")
    public ResponseEntity<List<Exam>> getCompletedExams() {
        List<Exam> exams = examService.getCompletedExams();
        return ResponseEntity.ok(exams);
    }
    
    @PutMapping("/{examId}/update-total-marks")
    public ResponseEntity<Void> updateExamTotalMarks(@PathVariable Long examId, @RequestParam Integer totalMarks) {
        examService.updateTotalMarks(examId, totalMarks);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Exam Service is running!");
    }
    
    @GetMapping("/db-health")
    public ResponseEntity<?> dbHealth() {
        try {
            long count = examService.getExamCount();
            return ResponseEntity.ok(Map.of("status", "OK", "examCount", count));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("status", "ERROR", "error", e.getMessage()));
        }
    }
    
    @PostMapping("/simple-test")
    public ResponseEntity<?> simpleTest() {
        try {
            Exam exam = new Exam();
            exam.setTitle("Test Exam " + System.currentTimeMillis());
            exam.setDescription("Test Description");
            exam.setDurationMinutes(60);
            exam.setMaxAttempts(1);
            exam.setTotalMarks(100);
            exam.setCreatedBy(1L);
            
            Exam created = examService.createExam(exam);
            return ResponseEntity.ok(Map.of("success", true, "examId", created.getId(), "title", created.getTitle()));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("success", false, "error", e.getMessage(), "type", e.getClass().getSimpleName()));
        }
    }
    
    @PostMapping("/test-create")
    public ResponseEntity<?> testCreateExam(@RequestBody Exam exam) {
        try {
            System.out.println("Received exam data: " + exam);
            // Set default values for testing
            if (exam.getCreatedBy() == null) {
                exam.setCreatedBy(1L);
            }
            System.out.println("Creating exam with data: " + exam);
            Exam createdExam = examService.createExam(exam);
            System.out.println("Successfully created exam: " + createdExam.getId());
            return ResponseEntity.ok(createdExam);
        } catch (Exception e) {
            System.err.println("Error creating exam: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage(), "type", e.getClass().getSimpleName()));
        }
    }
    
    @GetMapping("/debug/{examId}/selective-status")
    public ResponseEntity<?> debugSelectiveStatus(@PathVariable Long examId) {
        try {
            boolean hasSelective = examService.hasSelectivePublishing(examId);
            List<Long> studentIds = examService.getSelectiveStudentIds(examId);
            return ResponseEntity.ok(Map.of(
                "examId", examId,
                "hasSelectivePublishing", hasSelective,
                "selectiveStudentIds", studentIds,
                "studentCount", studentIds.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/test-auth")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or hasAuthority('ROLE_TEACHER')")
    public ResponseEntity<?> testAuth() {
        return ResponseEntity.ok(Map.of("message", "Authentication successful", "user", SecurityContextHolder.getContext().getAuthentication().getName()));
    }
}
