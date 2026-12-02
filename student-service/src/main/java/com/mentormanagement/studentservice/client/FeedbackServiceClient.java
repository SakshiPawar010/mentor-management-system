package com.mentormanagement.studentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "feedback-service", url = "http://localhost:8085", configuration = com.mentormanagement.studentservice.config.FeignClientConfig.class)
public interface FeedbackServiceClient {
    @PostMapping("/api/feedback")
    Map<String, Object> submitFeedback(@RequestBody Map<String, Object> feedback);
}
