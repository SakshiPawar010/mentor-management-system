package com.mentormanagement.adminservice.client;

import com.mentormanagement.adminservice.config.FeignClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "mentor-service", configuration = FeignClientConfig.class, url = "http://localhost:8084")
public interface MentorServiceClient {

    @GetMapping("/api/mentors")
    List<Map<String, Object>> getAllMentors();

    @DeleteMapping("/api/mentors/{id}")
    void deleteMentor(@PathVariable("id") Long id);
}
