package com.mentormanagement.studentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "mentor-service", url = "http://localhost:8084", configuration = com.mentormanagement.studentservice.config.FeignClientConfig.class)
public interface MentorServiceClient {
    @GetMapping("/api/mentors")
    List<Map<String, Object>> getAllMentors();
    
    @GetMapping("/api/mentors/{id}")
    Map<String, Object> getMentorById(@PathVariable("id") Long id);
}
