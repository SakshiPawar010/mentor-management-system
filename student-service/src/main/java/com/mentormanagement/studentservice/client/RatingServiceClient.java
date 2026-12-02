package com.mentormanagement.studentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "rating-service", url = "http://localhost:8086", configuration = com.mentormanagement.studentservice.config.FeignClientConfig.class)
public interface RatingServiceClient {
    @GetMapping("/api/ratings/mentor/{mentorId}/average")
    Map<String, Object> getMentorAverageRating(@PathVariable("mentorId") Long mentorId);
    
    @PostMapping("/api/ratings")
    Map<String, Object> submitRating(@RequestBody Map<String, Object> rating);
}
