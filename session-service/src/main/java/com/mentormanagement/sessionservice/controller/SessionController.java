package com.mentormanagement.sessionservice.controller;

import com.mentormanagement.sessionservice.entity.Session;
import com.mentormanagement.sessionservice.entity.SessionBooking;
import com.mentormanagement.sessionservice.entity.SessionBooking.BookingStatus;
import com.mentormanagement.sessionservice.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    @Autowired private SessionService sessionService;

    // ===== SESSION ENDPOINTS =====

    @PostMapping("/schedule")
    public ResponseEntity<?> scheduleSession(@RequestBody Map<String, Object> request) {
        try {
            Session session = new Session();
            session.setMentorId(Long.valueOf(request.get("mentorId").toString()));
            session.setMeetingLink(request.get("meetingLink").toString());
            session.setSubject(request.containsKey("subject") ? request.get("subject").toString() : "General Session");
            session.setStartTime(LocalDateTime.parse(request.get("startTime").toString()));
            session.setEndTime(LocalDateTime.parse(request.get("endTime").toString()));
            Long mentorUserId = request.containsKey("mentorUserId") && request.get("mentorUserId") != null
                ? Long.valueOf(request.get("mentorUserId").toString()) : session.getMentorId();
            Session saved = sessionService.scheduleSession(session);
            sessionService.notifyMentor(saved, mentorUserId);
            return ResponseEntity.ok(Map.of("success", true, "sessionId", saved.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllSessions() {
        return ResponseEntity.ok(sessionService.getAllSessions());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSessionById(@PathVariable Long id) {
        try { return ResponseEntity.ok(sessionService.getSessionById(id)); }
        catch (Exception e) { return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage())); }
    }

    @GetMapping("/mentor/{mentorId}")
    public ResponseEntity<?> getSessionsByMentor(@PathVariable Long mentorId) {
        return ResponseEntity.ok(sessionService.getSessionsByMentor(mentorId));
    }

    // Get student's booked sessions with their booking status
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getSessionsByStudent(@PathVariable Long studentId) {
        List<SessionBooking> bookings = sessionService.getBookingsByStudent(studentId);
        List<Map<String, Object>> result = bookings.stream().map(b -> {
            Session s = sessionService.getSessionById(b.getSessionId());
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id",            s.getId());
            map.put("subject",       s.getSubject());
            map.put("mentorId",      s.getMentorId());
            map.put("startTime",     s.getStartTime());
            map.put("endTime",       s.getEndTime());
            map.put("sessionStatus", s.getStatus());
            map.put("bookingStatus", b.getStatus()); // per-student status
            map.put("meetingLink",   s.getMeetingLink());
            map.put("recordingLink", s.getRecordingLink());
            map.put("bookingId",     b.getId());
            map.put("bookedAt",      b.getBookedAt());
            return map;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // Book a session — creates PENDING booking
    @PutMapping("/{id}/book")
    public ResponseEntity<?> bookSession(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            Long studentId = Long.valueOf(request.get("studentId").toString());
            SessionBooking booking = sessionService.bookSession(id, studentId);
            Session session = sessionService.getSessionById(id);
            Long mentorUserId = request.containsKey("mentorUserId") && request.get("mentorUserId") != null
                ? Long.valueOf(request.get("mentorUserId").toString()) : session.getMentorId();
            sessionService.notifyStudentBooked(session, studentId, mentorUserId);
            return ResponseEntity.ok(Map.of("success", true, "bookingId", booking.getId(), "bookingStatus", booking.getStatus()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Get all bookings for a session (mentor sees all students + their statuses)
    @GetMapping("/{id}/bookings")
    public ResponseEntity<?> getSessionBookings(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.getBookingsBySession(id));
    }

    // NEW: Mentor updates booking status for a specific student
    @PutMapping("/{sessionId}/bookings/{studentId}/status")
    public ResponseEntity<?> updateBookingStatus(@PathVariable Long sessionId,
                                                  @PathVariable Long studentId,
                                                  @RequestBody Map<String, String> request) {
        try {
            BookingStatus status = BookingStatus.valueOf(request.get("status"));
            SessionBooking updated = sessionService.updateBookingStatus(sessionId, studentId, status);
            return ResponseEntity.ok(Map.of("success", true, "bookingStatus", updated.getStatus()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Mentor updates session-level status (OPEN/CLOSED/COMPLETED)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateSessionStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            Session.SessionStatus status = Session.SessionStatus.valueOf(request.get("status"));
            Session updated = sessionService.updateSessionStatus(id, status);
            return ResponseEntity.ok(Map.of("success", true, "session", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/{id}/recording")
    public ResponseEntity<?> addRecordingLink(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String recordingLink = request.get("recordingLink");
            if (recordingLink == null || recordingLink.isBlank())
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "recordingLink is required"));
            Session updated = sessionService.addRecordingLink(id, recordingLink);
            return ResponseEntity.ok(Map.of("success", true, "session", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
