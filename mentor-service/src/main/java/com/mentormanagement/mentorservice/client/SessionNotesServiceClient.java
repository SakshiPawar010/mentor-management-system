package com.mentormanagement.mentorservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@FeignClient(name = "session-notes-service", url = "http://localhost:8087", configuration = com.mentormanagement.mentorservice.config.FeignClientConfig.class)
public interface SessionNotesServiceClient {
    
    @PostMapping("/api/session-notes")
    Map<String, Object> addSessionNotes(@RequestBody Map<String, Object> request);
    
    @GetMapping("/api/session-notes/session/{sessionId}")
    Map<String, Object> getSessionNotes(@PathVariable("sessionId") Long sessionId);
    
    @PutMapping("/api/session-notes/{id}")
    Map<String, Object> updateSessionNotes(@PathVariable("id") Long id, @RequestBody Map<String, Object> request);
}
