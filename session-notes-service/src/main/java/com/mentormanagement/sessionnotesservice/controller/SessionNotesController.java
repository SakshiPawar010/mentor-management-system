package com.mentormanagement.sessionnotesservice.controller;

import com.mentormanagement.sessionnotesservice.entity.SessionNotes;
import com.mentormanagement.sessionnotesservice.service.SessionNotesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/session-notes")
public class SessionNotesController {

    @Autowired private SessionNotesService sessionNotesService;

    @PostMapping
    public ResponseEntity<?> addNotes(@RequestBody Map<String, Object> request) {
        try {
            Long sessionId = Long.valueOf(request.get("sessionId").toString());
            SessionNotes notes = sessionNotesService.addSessionNotes(
                sessionId,
                request.get("topicsCovered") != null ? request.get("topicsCovered").toString() : null,
                request.get("suggestions") != null ? request.get("suggestions").toString() : null,
                request.get("additionalNotes") != null ? request.get("additionalNotes").toString()
                    : request.get("notes") != null ? request.get("notes").toString() : null
            );
            return ResponseEntity.ok(Map.of("success", true, "notesId", notes.getId(), "notes", notes));
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg != null && msg.contains("already exist")) {
                return ResponseEntity.status(409).body(Map.of("success", false, "message", msg));
            }
            if (msg != null && msg.contains("Session not found")) {
                return ResponseEntity.status(404).body(Map.of("success", false, "message", msg));
            }
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", msg));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<?> getNotes(@PathVariable Long sessionId) {
        SessionNotes notes = sessionNotesService.getSessionNotes(sessionId);
        return notes != null ? ResponseEntity.ok(notes) : ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateNotes(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Long sessionId = Long.valueOf(request.get("sessionId").toString());
            SessionNotes notes = sessionNotesService.updateSessionNotes(
                sessionId,
                request.get("topicsCovered") != null ? request.get("topicsCovered").toString() : null,
                request.get("suggestions") != null ? request.get("suggestions").toString() : null,
                request.get("additionalNotes") != null ? request.get("additionalNotes").toString() : null
            );
            return ResponseEntity.ok(Map.of("success", true, "notes", notes));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/session/{sessionId}/interview-prep")
    public ResponseEntity<?> getInterviewPrep(@PathVariable Long sessionId) {
        try {
            SessionNotes notes = sessionNotesService.getSessionNotes(sessionId);
            if (notes == null)
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "No session notes found for session: " + sessionId));
            String topics = notes.getTopicsCovered();
            if (topics == null || topics.isBlank())
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "No topics found in session notes"));
            List<Map<String, String>> questions = sessionNotesService.generateInterviewQuestions(topics);
            return ResponseEntity.ok(Map.of("success", true, "sessionId", sessionId, "topicsCovered", topics, "interviewQuestions", questions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
