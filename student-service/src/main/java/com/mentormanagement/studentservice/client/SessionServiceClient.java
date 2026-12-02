package com.mentormanagement.studentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "session-service", url = "http://localhost:8083", configuration = com.mentormanagement.studentservice.config.FeignClientConfig.class)
public interface SessionServiceClient {
    @GetMapping("/api/sessions")
    List<Map<String, Object>> getAllSessions();
}
