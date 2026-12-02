package com.mentormanagement.adminservice.client;

import com.mentormanagement.adminservice.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;
import java.util.Map;

@FeignClient(name = "feedback-service", configuration = FeignClientConfig.class, url = "http://localhost:8085")
public interface FeedbackServiceClient {

    @GetMapping("/api/feedback")
    List<Map<String, Object>> getAllFeedback();
}
