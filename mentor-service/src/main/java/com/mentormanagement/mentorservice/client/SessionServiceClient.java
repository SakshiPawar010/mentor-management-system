package com.mentormanagement.mentorservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "session-service", url = "http://localhost:8083", configuration = com.mentormanagement.mentorservice.config.FeignClientConfig.class)
public interface SessionServiceClient {
    
    @PostMapping("/api/sessions/schedule")
    Map<String, Object> scheduleSession(@RequestBody Map<String, Object> request);
    
    @GetMapping("/api/sessions/{sessionId}")
    Map<String, Object> getSessionById(@PathVariable("sessionId") Long sessionId);
    
    @GetMapping("/api/sessions/mentor/{mentorId}")
    List<Map<String, Object>> getMentorSessions(@PathVariable("mentorId") Long mentorId);
    
    @PutMapping("/api/sessions/{sessionId}/status")
    Map<String, Object> updateSessionStatus(@PathVariable("sessionId") Long sessionId, @RequestBody Map<String, String> request);

    @PutMapping("/api/sessions/{sessionId}/bookings/{studentId}/status")
    Map<String, Object> updateBookingStatus(@PathVariable("sessionId") Long sessionId,
                                             @PathVariable("studentId") Long studentId,
                                             @RequestBody Map<String, String> request);

    @GetMapping("/api/sessions/{sessionId}/bookings")
    List<Map<String, Object>> getSessionBookings(@PathVariable("sessionId") Long sessionId);

    @PutMapping("/api/sessions/{sessionId}/recording")
    Map<String, Object> addRecordingLink(@PathVariable("sessionId") Long sessionId, @RequestBody Map<String, String> request);
}
