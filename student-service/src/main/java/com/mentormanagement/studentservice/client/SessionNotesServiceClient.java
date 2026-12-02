package com.mentormanagement.studentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@FeignClient(name = "session-notes-service", url = "http://localhost:8087", configuration = com.mentormanagement.studentservice.config.FeignClientConfig.class)
public interface SessionNotesServiceClient {
    @GetMapping("/api/session-notes/session/{sessionId}")
    Map<String, Object> getSessionNotes(@PathVariable("sessionId") Long sessionId);
}
