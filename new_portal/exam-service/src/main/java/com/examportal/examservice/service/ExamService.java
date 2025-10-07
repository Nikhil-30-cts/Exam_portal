package com.examportal.examservice.service;

import com.examportal.examservice.client.NotificationClient;
import com.examportal.examservice.client.QuestionClient;
import com.examportal.examservice.entity.Exam;
import com.examportal.examservice.entity.ExamStatus;
import com.examportal.examservice.entity.ExamStudent;
import com.examportal.examservice.repository.ExamRepository;
import com.examportal.examservice.repository.ExamStudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExamService {
    
    private final ExamRepository examRepository;
    private final ExamStudentRepository examStudentRepository;
    private final NotificationClient notificationClient;
    private final QuestionClient questionClient;
    
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }
    
    public Page<Exam> getAllExams(Pageable pageable) {
        return examRepository.findAll(pageable);
    }
    
    public Page<Exam> getExamsByStatus(ExamStatus status, Pageable pageable) {
        return examRepository.findByStatus(status, pageable);
    }
    
    public Page<Exam> searchExams(String title, Pageable pageable) {
        return examRepository.findByTitleContainingIgnoreCase(title, pageable);
    }
    
    public Exam getExamById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exam not found with id: " + id));
    }
    
    public Exam createExam(Exam exam) {
        // Set defaults if not provided
        if (exam.getTitle() == null || exam.getTitle().trim().isEmpty()) {
            exam.setTitle("New Exam");
        }
        if (exam.getDescription() == null || exam.getDescription().trim().isEmpty()) {
            exam.setDescription("Exam description");
        }
        if (exam.getDurationMinutes() == null || exam.getDurationMinutes() <= 0) {
            exam.setDurationMinutes(60);
        }
        if (exam.getMaxAttempts() == null || exam.getMaxAttempts() <= 0) {
            exam.setMaxAttempts(1);
        }
        if (exam.getTotalMarks() == null || exam.getTotalMarks() <= 0) {
            exam.setTotalMarks(100);
        }
        
        exam.setCreatedAt(LocalDateTime.now());
        exam.setUpdatedAt(LocalDateTime.now());
        exam.setStatus(ExamStatus.DRAFT);
        
        // Auto-calculate passing marks as totalMarks/2
        if (exam.getTotalMarks() != null) {
            exam.setPassingMarks(exam.getTotalMarks() / 2);
        }
        
        return examRepository.save(exam);
    }
    
    public Exam updateExam(Long id, Exam examDetails) {
        Exam exam = getExamById(id);
        exam.setTitle(examDetails.getTitle());
        exam.setDescription(examDetails.getDescription());
        exam.setDurationMinutes(examDetails.getDurationMinutes());
        exam.setTotalMarks(examDetails.getTotalMarks());
        exam.setMaxAttempts(examDetails.getMaxAttempts());
        exam.setStartTime(examDetails.getStartTime());
        exam.setEndTime(examDetails.getEndTime());
        exam.setUpdatedAt(LocalDateTime.now());
        
        // Auto-calculate passing marks as totalMarks/2
        if (examDetails.getTotalMarks() != null) {
            exam.setPassingMarks(examDetails.getTotalMarks() / 2);
        }
        
        return examRepository.save(exam);
    }
    
    @Transactional
    public void deleteExam(Long id) {
        System.out.println("Starting deletion process for exam: " + id);
        
        // First try to delete questions via question service
        try {
            System.out.println("Attempting to delete questions via question service...");
            questionClient.deleteQuestionsByExamId(id);
            System.out.println("Successfully deleted questions via question service for exam: " + id);
        } catch (Exception e) {
            System.err.println("Failed to delete questions via service: " + e.getMessage());
            // Fallback to direct database deletion
            try {
                System.out.println("Falling back to direct database deletion...");
                examRepository.deleteQuestionsByExamId(id);
                System.out.println("Successfully deleted questions via database for exam: " + id);
            } catch (Exception dbError) {
                System.err.println("Failed to delete questions via database: " + dbError.getMessage());
                throw new RuntimeException("Failed to delete questions for exam: " + id, dbError);
            }
        }
        
        // Delete the exam
        try {
            examRepository.deleteById(id);
            System.out.println("Successfully deleted exam: " + id);
        } catch (Exception e) {
            System.err.println("Failed to delete exam: " + e.getMessage());
            throw new RuntimeException("Failed to delete exam: " + id, e);
        }
    }
    
    public List<Exam> getExamsByCreatedBy(Long createdBy) {
        return examRepository.findByCreatedBy(createdBy);
    }
    
    public List<Exam> getExamsByStatus(ExamStatus status) {
        return examRepository.findByStatus(status);
    }
    
    @Transactional
    public Exam publishExam(Long id) {
        Exam exam = getExamById(id);
        exam.setStatus(ExamStatus.ACTIVE);
        exam.setStartTime(LocalDateTime.now());
        exam.setEndTime(LocalDateTime.now().plusMinutes(exam.getDurationMinutes()));
        exam.setUpdatedAt(LocalDateTime.now());
        
        // Clear any existing selective publish records for this exam FIRST
        examStudentRepository.deleteByExamId(id);
        
        Exam savedExam = examRepository.save(exam);
        
        // Send notification to all students (non-blocking)
        try {
            System.out.println("📧 ExamService: Sending notification to all students for exam ID: " + id);
            String response = notificationClient.notifyExamPublished(id);
            System.out.println("📧 ExamService: Notification response: " + response);
        } catch (Exception e) {
            System.err.println("❌ ExamService: Failed to send notification (continuing anyway): " + e.getMessage());
            // Don't fail the publish operation due to notification issues
        }
        
        return savedExam;
    }
    
    @Transactional
    public Exam publishExamToStudents(Long id, List<Long> studentIds) {
        Exam exam = getExamById(id);
        exam.setStatus(ExamStatus.ACTIVE);
        exam.setStartTime(LocalDateTime.now());
        exam.setEndTime(LocalDateTime.now().plusMinutes(exam.getDurationMinutes()));
        exam.setUpdatedAt(LocalDateTime.now());
        
        Exam savedExam = examRepository.save(exam);
        
        // Clear existing records and save new selective publish records
        examStudentRepository.deleteByExamId(id);
        for (Long studentId : studentIds) {
            ExamStudent examStudent = new ExamStudent(id, studentId);
            examStudentRepository.save(examStudent);
        }
        
        // Send notification to selected students only
        try {
            System.out.println("📧 ExamService: Sending selective notification for exam ID: " + id + " to " + studentIds.size() + " students");
            String response = notificationClient.notifyExamPublishedToStudents(id, studentIds);
            System.out.println("📧 ExamService: Selective notification response: " + response);
        } catch (Exception e) {
            System.err.println("❌ ExamService: Failed to send selective notification: " + e.getMessage());
            e.printStackTrace();
        }
        
        return savedExam;
    }
    
    public Exam activateExam(Long id) {
        Exam exam = getExamById(id);
        exam.setStatus(ExamStatus.ACTIVE);
        exam.setStartTime(LocalDateTime.now());
        exam.setEndTime(LocalDateTime.now().plusMinutes(exam.getDurationMinutes()));
        exam.setUpdatedAt(LocalDateTime.now());
        return examRepository.save(exam);
    }
    
    @Transactional
    public Exam unpublishExam(Long id) {
        Exam exam = getExamById(id);
        exam.setStatus(ExamStatus.DRAFT);
        exam.setStartTime(null);
        exam.setEndTime(null);
        exam.setUpdatedAt(LocalDateTime.now());
        
        // Clear any existing selective publish records when unpublishing
        examStudentRepository.deleteByExamId(id);
        
        return examRepository.save(exam);
    }
    
    public List<Exam> getActiveExams() {
        return examRepository.findByStatus(ExamStatus.ACTIVE);
    }
    
    public List<Exam> getActiveExamsForStudent(Long studentId) {
        List<Exam> allActiveExams = examRepository.findByStatus(ExamStatus.ACTIVE);
        List<Long> selectiveExamIds = examStudentRepository.findExamIdsByStudentId(studentId);
        
        return allActiveExams.stream()
            .filter(exam -> {
                // Check if exam has selective publishing
                boolean hasSelectivePublishing = examStudentRepository.hasSelectivePublishing(exam.getId());
                if (!hasSelectivePublishing) {
                    // No selective records = published to all students
                    return true;
                } else {
                    // Has selective records = only show to selected students
                    return selectiveExamIds.contains(exam.getId());
                }
            })
            .toList();
    }
    
    public List<Exam> getUpcomingExams() {
        return examRepository.findUpcomingExams(ExamStatus.ACTIVE, LocalDateTime.now());
    }
    
    public List<Exam> getCompletedExams() {
        return examRepository.findCompletedExams(ExamStatus.ACTIVE, LocalDateTime.now());
    }
    
    public void updateTotalMarks(Long examId, Integer totalMarks) {
        Exam exam = getExamById(examId);
        exam.setTotalMarks(totalMarks);
        
        // Auto-calculate passing marks as totalMarks/2
        if (totalMarks != null) {
            exam.setPassingMarks(totalMarks / 2);
        }
        
        exam.setUpdatedAt(LocalDateTime.now());
        examRepository.save(exam);
    }
    
    public long getExamCount() {
        return examRepository.count();
    }
    
    public boolean hasSelectivePublishing(Long examId) {
        return examStudentRepository.hasSelectivePublishing(examId);
    }
    
    public List<Long> getSelectiveStudentIds(Long examId) {
        return examStudentRepository.findByExamId(examId)
                .stream()
                .map(ExamStudent::getStudentId)
                .toList();
    }
}
