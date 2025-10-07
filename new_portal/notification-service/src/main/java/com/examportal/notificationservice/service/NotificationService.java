package com.examportal.notificationservice.service;

import com.examportal.notificationservice.client.ExamClient;
import com.examportal.notificationservice.client.UserClient;
import com.examportal.notificationservice.entity.Notification;
import com.examportal.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final UserClient userClient;
    private final ExamClient examClient;
    private final FallbackNotificationService fallbackService;
    
    public String notifyExamPublished(Long examId) {
        try {
            System.out.println("NotificationService: Starting notification process for exam ID: " + (examId != null ? examId.toString().replaceAll("[\\r\\n]", "") : "null"));
            
            String examTitle = "Exam " + examId; // Fallback title
            List<Map<String, Object>> students = null;
            
            // Try to get exam details and students, but continue even if it fails
            try {
                Map<String, Object> exam = examClient.getExamById(examId);
                examTitle = (String) exam.get("title");
                System.out.println("NotificationService: Retrieved exam title: " + (examTitle != null ? examTitle.replaceAll("[\\r\\n]", "") : "null"));
            } catch (Exception e) {
                System.err.println("WARNING: NotificationService: Failed to get exam details: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
            }
            
            try {
                students = userClient.getAllStudents();
                System.out.println("NotificationService: Found " + (students != null ? students.size() : 0) + " students");
            } catch (Exception e) {
                System.err.println("WARNING: NotificationService: Feign failed, trying fallback: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
                return fallbackService.notifyExamPublishedFallback(examId);
            }
            
            if (students == null || students.isEmpty()) {
                return "No students found to notify";
            }

            // Batch create notifications to avoid N+1 problem
            List<Notification> notifications = new ArrayList<>();
            for (Map<String, Object> student : students) {
                try {
                    Long userId = ((Number) student.get("id")).longValue();
                    String username = (String) student.get("username");
                    
                    Notification notification = new Notification(
                        userId,
                        examId,
                        "New Exam Published",
                        "A new exam '" + (examTitle != null ? examTitle.replaceAll("[\\r\\n]", "") : "Exam") + "' has been published and is now available for you to take.",
                        "EXAM_PUBLISHED"
                    );
                    
                    notifications.add(notification);
                    System.out.println("NotificationService: Prepared notification for student: " + (username != null ? username.replaceAll("[\\r\\n]", "") : "unknown") + " (ID: " + userId + ")");
                } catch (Exception e) {
                    System.err.println("WARNING: NotificationService: Failed to prepare notification for student: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
                }
            }
            
            // Batch save all notifications
            int notificationCount = 0;
            if (!notifications.isEmpty()) {
                try {
                    notificationRepository.saveAll(notifications);
                    notificationCount = notifications.size();
                } catch (Exception e) {
                    System.err.println("WARNING: NotificationService: Failed to save notifications: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
                }
            }
            
            String result = "Notifications sent to " + notificationCount + " students";
            System.out.println("NotificationService: " + (result != null ? result.replaceAll("[\\r\\n]", "") : "null"));
            return result;
        } catch (Exception e) {
            System.err.println("ERROR: NotificationService Error: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
            e.printStackTrace();
            return "Error sending notifications: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error");
        }
    }
    
    public List<Notification> getNotificationsByUser(Long userId) {
        try {
            return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        } catch (Exception e) {
            System.err.println("ERROR: Error fetching notifications for user " + userId + ": " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
            e.printStackTrace();
            return List.of();
        }
    }
    
    public List<Notification> getUnreadNotificationsByUser(Long userId) {
        try {
            return notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(userId, false);
        } catch (Exception e) {
            System.err.println("ERROR: Error fetching unread notifications for user " + userId + ": " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
            e.printStackTrace();
            return List.of();
        }
    }
    
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null) {
            notification.setIsRead(true);
            notificationRepository.save(notification);
        }
    }
    
    public String testStudentFetch() {
        try {
            System.out.println("Testing student fetch...");
            List<Map<String, Object>> students = userClient.getAllStudents();
            StringBuilder result = new StringBuilder();
            result.append("Found ").append(students.size()).append(" students:\n");
            for (Map<String, Object> student : students) {
                result.append("- ID: ").append(student.get("id"))
                      .append(", Username: ").append(student.get("username"))
                      .append(", Role: ").append(student.get("role")).append("\n");
            }
            System.out.println("Student fetch successful");
            return result.toString();
        } catch (Exception e) {
            System.err.println("ERROR: Student fetch failed: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
            e.printStackTrace();
            return "Error fetching students: " + e.getClass().getSimpleName() + " - " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error");
        }
    }
    
    public String createTestNotification(Long userId) {
        try {
            Notification notification = new Notification(
                userId,
                999L, // Test exam ID
                "Test Notification",
                "This is a test notification to verify the system is working.",
                "TEST"
            );
            
            notificationRepository.save(notification);
            return "Test notification created successfully for user ID: " + userId;
        } catch (Exception e) {
            return "Error creating test notification: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error");
        }
    }
    
    public long getNotificationCount() {
        return notificationRepository.count();
    }
    
    public NotificationRepository getNotificationRepository() {
        return notificationRepository;
    }
    
    public String notifyExamPublishedToStudents(Long examId, List<Long> studentIds) {
        try {
            System.out.println("NotificationService: Starting selective notification for exam ID: " + (examId != null ? examId.toString().replaceAll("[\\r\\n]", "") : "null") + " to " + (studentIds != null ? studentIds.size() : 0) + " students");
            
            String examTitle = "Exam " + examId; // Fallback title
            
            // Try to get exam details
            try {
                Map<String, Object> exam = examClient.getExamById(examId);
                examTitle = (String) exam.get("title");
                System.out.println("NotificationService: Retrieved exam title: " + (examTitle != null ? examTitle.replaceAll("[\\r\\n]", "") : "null"));
            } catch (Exception e) {
                System.err.println("WARNING: NotificationService: Failed to get exam details: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
            }
            
            // Batch create notifications for selected students to avoid N+1 problem
            List<Notification> notifications = new ArrayList<>();
            for (Long studentId : studentIds) {
                try {
                    Notification notification = new Notification(
                        studentId,
                        examId,
                        "New Exam Published",
                        "A new exam '" + (examTitle != null ? examTitle.replaceAll("[\\r\\n]", "") : "Exam") + "' has been published and is now available for you to take.",
                        "EXAM_PUBLISHED"
                    );
                    
                    notifications.add(notification);
                    System.out.println("NotificationService: Prepared notification for student ID: " + studentId);
                } catch (Exception e) {
                    System.err.println("WARNING: NotificationService: Failed to prepare notification for student ID " + studentId + ": " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
                }
            }
            
            // Batch save all notifications
            int notificationCount = 0;
            if (!notifications.isEmpty()) {
                try {
                    notificationRepository.saveAll(notifications);
                    notificationCount = notifications.size();
                } catch (Exception e) {
                    System.err.println("WARNING: NotificationService: Failed to save selective notifications: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
                }
            }
            
            String result = "Selective notifications sent to " + notificationCount + " students";
            System.out.println("NotificationService: " + (result != null ? result.replaceAll("[\\r\\n]", "") : "null"));
            return result;
        } catch (Exception e) {
            System.err.println("ERROR: NotificationService Error: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error"));
            e.printStackTrace();
            return "Error sending selective notifications: " + (e.getMessage() != null ? e.getMessage().replaceAll("[\\r\\n]", "") : "Unknown error");
        }
    }
}