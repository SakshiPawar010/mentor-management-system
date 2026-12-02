package com.mentormanagement.sessionnotesservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "session-service", url = "http://localhost:8083", configuration = com.mentormanagement.sessionnotesservice.config.FeignClientConfig.class)
public interface SessionServiceClient {
    
    @GetMapping("/api/sessions/{id}")
    Map<String, Object> getSessionById(@PathVariable("id") Long id);
}
