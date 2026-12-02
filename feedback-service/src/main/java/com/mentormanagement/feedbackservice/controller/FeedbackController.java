package com.mentormanagement.feedbackservice.controller;

import com.mentormanagement.feedbackservice.entity.Feedback;
import com.mentormanagement.feedbackservice.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {
    @Autowired
    private FeedbackService feedbackService;
    
    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody Map<String, Object> request) {
        try {
            Long sessionId = Long.valueOf(request.get("sessionId").toString());
            Long studentId = Long.valueOf(request.get("studentId").toString());
            String feedbackMessage = request.get("feedbackMessage").toString();
            
            Feedback feedback = feedbackService.addFeedback(sessionId, studentId, feedbackMessage);
            return ResponseEntity.ok(Map.of("success", true, "feedbackId", feedback.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/{sessionId}")
    public ResponseEntity<?> addFeedbackBySession(@PathVariable Long sessionId, @RequestBody Map<String, Object> request) {
        try {
            Long studentId = Long.valueOf(request.get("studentId").toString());
            String feedbackMessage = request.get("feedbackMessage").toString();
            
            Feedback feedback = feedbackService.addFeedback(sessionId, studentId, feedbackMessage);
            return ResponseEntity.ok(Map.of("success", true, "feedbackId", feedback.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }
    
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<?> getFeedbackBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(feedbackService.getFeedbackBySession(sessionId));
    }
}
