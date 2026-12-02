package com.mentormanagement.mentorservice.controller;

import com.mentormanagement.mentorservice.entity.Mentor;
import com.mentormanagement.mentorservice.service.MentorService;
import com.mentormanagement.mentorservice.client.SessionServiceClient;
import com.mentormanagement.mentorservice.client.SessionNotesServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/mentors")
public class MentorController {
    
    @Autowired
    private MentorService mentorService;
    
    @Autowired
    private SessionServiceClient sessionServiceClient;
    
    @Autowired
    private SessionNotesServiceClient sessionNotesServiceClient;
    
    @Autowired
    private com.mentormanagement.mentorservice.util.JwtUtil jwtUtil;
    
    // Read-only endpoints for inter-service communication
    @GetMapping
    public ResponseEntity<?> getAllMentors() {
        try {
            System.out.println("[MENTOR-CONTROLLER] getAllMentors() called");
            List<Mentor> mentors = mentorService.getAllMentors();
            System.out.println("[MENTOR-CONTROLLER] Service returned " + mentors.size() + " mentors");
            return ResponseEntity.ok(mentors);
        } catch (Exception e) {
            System.err.println("[MENTOR-CONTROLLER ERROR] " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to fetch mentors: " + e.getMessage(),
                "mentors", List.of()
            ));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getMentorById(@PathVariable Long id) {
        try {
            Mentor mentor = mentorService.getMentorById(id);
            return mentor != null ? ResponseEntity.ok(mentor) : ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // Internal endpoint for User Service to create mentor profile
    @PostMapping("/create")
    public ResponseEntity<?> createMentor(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String expertise = request.get("expertise") != null ? request.get("expertise").toString() : null;
            String experience = request.get("experience") != null ? request.get("experience").toString() : null;
            
            Mentor mentor = mentorService.createMentor(userId, expertise, experience);
            return ResponseEntity.ok(Map.of("success", true, "mentorId", mentor.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // Update mentor profile using JWT token
    @PutMapping("/profile")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<?> updateProfile(@RequestHeader("Authorization") String authHeader,
                                           @RequestBody Map<String, String> request) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);
            
            Mentor mentor = mentorService.getAllMentors().stream()
                .filter(m -> m.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Mentor profile not found"));
            
            Mentor updated = mentorService.updateMentor(
                mentor.getId(),
                request.get("expertise"),
                request.get("experience"),
                request.get("bio")
            );
            return ResponseEntity.ok(Map.of("success", true, "mentor", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // Delete mentor (Admin only - no auth check, handled by Admin Service)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMentor(@PathVariable Long id) {
        try {
            mentorService.deleteMentor(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Mentor deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    

    
    // Session Management
    @PostMapping("/sessions/schedule")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<?> scheduleSession(HttpServletRequest httpRequest,
                                             @RequestBody Map<String, Object> request) {
        try {
            String authHeader = httpRequest.getHeader("Authorization");
            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);
            
            Mentor mentor = mentorService.getAllMentors().stream()
                .filter(m -> m.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Mentor profile not found"));
            
            request.put("mentorId", mentor.getId());
            request.put("mentorUserId", userId);
            request.put("studentId", 0L);
            
            return ResponseEntity.ok(sessionServiceClient.scheduleSession(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    

    
    @PutMapping("/sessions/{sessionId}/status")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<?> updateSessionStatus(@PathVariable Long sessionId,
                                                 @RequestBody Map<String, String> request,
                                                 HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.extractUserId(token);
            Mentor mentor = mentorService.getAllMentors().stream()
                .filter(m -> m.getUserId().equals(userId)).findFirst()
                .orElseThrow(() -> new RuntimeException("Mentor profile not found"));
            Map<String, Object> session = sessionServiceClient.getSessionById(sessionId);
            if (!Long.valueOf(session.get("mentorId").toString()).equals(mentor.getId()))
                return ResponseEntity.status(403).body(Map.of("success", false, "message", "Not your session"));
            return ResponseEntity.ok(sessionServiceClient.updateSessionStatus(sessionId, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // NEW: Update booking status for a specific student
    @PutMapping("/sessions/{sessionId}/bookings/{studentId}/status")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long sessionId,
                                                  @PathVariable Long studentId,
                                                  @RequestBody Map<String, String> request,
                                                  HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.extractUserId(token);
            Mentor mentor = mentorService.getAllMentors().stream()
                .filter(m -> m.getUserId().equals(userId)).findFirst()
                .orElseThrow(() -> new RuntimeException("Mentor profile not found"));
            Map<String, Object> session = sessionServiceClient.getSessionById(sessionId);
            if (!Long.valueOf(session.get("mentorId").toString()).equals(mentor.getId()))
                return ResponseEntity.status(403).body(Map.of("success", false, "message", "Not your session"));
            return ResponseEntity.ok(sessionServiceClient.updateBookingStatus(sessionId, studentId, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/sessions/{sessionId}/recording")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<?> addRecordingLink(@PathVariable Long sessionId,
                                              @RequestBody Map<String, String> request,
                                              HttpServletRequest httpRequest) {
        try {
            String token = httpRequest.getHeader("Authorization").substring(7);
            Long userId = jwtUtil.extractUserId(token);
            Mentor mentor = mentorService.getAllMentors().stream()
                .filter(m -> m.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Mentor profile not found"));

            Map<String, Object> session = sessionServiceClient.getSessionById(sessionId);
            Long sessionMentorId = Long.valueOf(session.get("mentorId").toString());
            if (!sessionMentorId.equals(mentor.getId())) {
                return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", "You can only add recording link to your own sessions"
                ));
            }
            String status = session.get("status") != null ? session.get("status").toString() : "";
            if (!"COMPLETED".equals(status)) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Recording link can only be added after session is COMPLETED. Current status: " + status
                ));
            }
            return ResponseEntity.ok(sessionServiceClient.addRecordingLink(sessionId, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // Session Notes Management
    @PostMapping("/session-notes")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<?> addSessionNotes(@RequestBody Map<String, Object> request) {
        try {
            return ResponseEntity.ok(sessionNotesServiceClient.addSessionNotes(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    

    
    @PutMapping("/session-notes/{id}")
    @PreAuthorize("hasRole('MENTOR')")
    public ResponseEntity<?> updateSessionNotes(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            return ResponseEntity.ok(sessionNotesServiceClient.updateSessionNotes(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}