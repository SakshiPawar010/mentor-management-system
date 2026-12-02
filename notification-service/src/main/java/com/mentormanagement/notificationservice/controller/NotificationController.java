package com.mentormanagement.notificationservice.controller;

import com.mentormanagement.notificationservice.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/session-created")
    public ResponseEntity<?> sessionCreated(@RequestBody Map<String, Object> request) {
        try {
            emailService.sendSessionCreatedToMentor(
                request.get("mentorEmail").toString(),
                request.get("mentorName").toString(),
                request.get("subject").toString(),
                request.get("startTime").toString(),
                request.get("meetingLink").toString()
            );
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/session-booked")
    public ResponseEntity<?> sessionBooked(@RequestBody Map<String, Object> request) {
        try {
            emailService.sendSessionBookedToStudent(
                request.get("toEmail").toString(),
                request.get("studentName").toString(),
                request.get("mentorName").toString(),
                request.get("subject").toString(),
                request.get("startTime").toString(),
                request.get("meetingLink").toString()
            );
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // NEW: Notify mentor when student books
    @PostMapping("/session-booked-mentor")
    public ResponseEntity<?> sessionBookedMentor(@RequestBody Map<String, Object> request) {
        try {
            emailService.sendSessionBookedToMentor(
                request.get("mentorEmail").toString(),
                request.get("mentorName").toString(),
                request.get("studentName").toString(),
                request.get("subject").toString(),
                request.get("startTime").toString(),
                Long.valueOf(request.get("sessionId").toString())
            );
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // NEW: Notify student when mentor confirms (SCHEDULED)
    @PostMapping("/session-confirmed")
    public ResponseEntity<?> sessionConfirmed(@RequestBody Map<String, Object> request) {
        try {
            emailService.sendSessionConfirmedToStudent(
                request.get("studentEmail").toString(),
                request.get("studentName").toString(),
                request.get("mentorName").toString(),
                request.get("subject").toString(),
                request.get("startTime").toString(),
                request.get("meetingLink").toString()
            );
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // NEW: Notify student when mentor cancels
    @PostMapping("/session-cancelled")
    public ResponseEntity<?> sessionCancelled(@RequestBody Map<String, Object> request) {
        try {
            emailService.sendSessionCancelledToStudent(
                request.get("studentEmail").toString(),
                request.get("studentName").toString(),
                request.get("mentorName").toString(),
                request.get("subject").toString(),
                request.get("startTime").toString()
            );
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // NEW: Notify student when session is missed
    @PostMapping("/session-missed-student")
    public ResponseEntity<?> sessionMissedStudent(@RequestBody Map<String, Object> request) {
        try {
            emailService.sendSessionMissedToStudent(
                request.get("studentEmail").toString(),
                request.get("studentName").toString(),
                request.get("mentorName").toString(),
                request.get("subject").toString(),
                request.get("startTime").toString(),
                Long.valueOf(request.get("sessionId").toString())
            );
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/missed-session")
    public ResponseEntity<?> missedSession(@RequestBody Map<String, Object> request) {
        try {
            emailService.sendMissedSessionAlertToMentor(
                request.get("mentorEmail").toString(),
                request.get("mentorName").toString(),
                request.get("studentName").toString(),
                Long.valueOf(request.get("sessionId").toString()),
                request.get("subject").toString(),
                request.get("startTime").toString()
            );
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
