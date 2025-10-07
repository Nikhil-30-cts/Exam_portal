package com.examportal.examservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class NotificationFeignConfig {
    @Bean
    public RequestInterceptor notificationRequestInterceptor() {
        return template -> {
            // Don't forward any authentication headers to notification service
        };
    }
}

@FeignClient(name = "notification-service", configuration = NotificationFeignConfig.class)
public interface NotificationClient {
    
    @PostMapping("/api/notifications/exam-published/{examId}")
    String notifyExamPublished(@PathVariable("examId") Long examId);
    
    @PostMapping("/api/notifications/exam-published-selective/{examId}")
    String notifyExamPublishedToStudents(@PathVariable("examId") Long examId, @RequestBody List<Long> studentIds);
}