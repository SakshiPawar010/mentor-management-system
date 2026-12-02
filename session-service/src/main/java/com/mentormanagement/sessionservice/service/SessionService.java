package com.mentormanagement.sessionservice.service;

import com.mentormanagement.sessionservice.entity.Session;
import com.mentormanagement.sessionservice.entity.SessionBooking;
import com.mentormanagement.sessionservice.entity.SessionBooking.BookingStatus;
import com.mentormanagement.sessionservice.repository.SessionBookingRepository;
import com.mentormanagement.sessionservice.repository.SessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class SessionService {

    @Autowired private SessionRepository sessionRepository;
    @Autowired private SessionBookingRepository bookingRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${notification.service.url}") private String notificationUrl;
    @Value("${user.service.url}")         private String userServiceUrl;

    // ===== HELPER =====
    private void createInAppNotification(Long userId, String title, String message, String type) {
        try {
            Map<String, Object> p = new java.util.HashMap<>();
            p.put("userId", userId); p.put("title", title);
            p.put("message", message); p.put("type", type);
            restTemplate.postForObject(userServiceUrl + "/api/notifications", p, Map.class);
        } catch (Exception e) {
            System.err.println("[SESSION] In-app notif failed: " + e.getMessage());
        }
    }

    private Map<String, Object> getUserInfo(Long userId) {
        try { return restTemplate.getForObject(userServiceUrl + "/api/users/" + userId + "/email", Map.class); }
        catch (Exception e) { return null; }
    }

    private Long getMentorUserId(Long mentorId) {
        try {
            Map data = restTemplate.getForObject("http://localhost:8084/api/mentors/" + mentorId, Map.class);
            if (data != null && data.get("userId") != null) return Long.valueOf(data.get("userId").toString());
        } catch (Exception ignored) {}
        return mentorId;
    }

    // ===== SESSION CRUD =====
    public Session scheduleSession(Session session) {
        session.setStatus(Session.SessionStatus.OPEN);
        return sessionRepository.save(session);
    }

    public List<Session> getAllSessions() { return sessionRepository.findAll(); }

    public Session getSessionById(Long id) {
        return sessionRepository.findById(id).orElseThrow(() -> new RuntimeException("Session not found: " + id));
    }

    public List<Session> getSessionsByMentor(Long mentorId) {
        return sessionRepository.findByMentorId(mentorId);
    }

    public Session updateSessionStatus(Long id, Session.SessionStatus status) {
        Session session = getSessionById(id);
        session.setStatus(status);
        return sessionRepository.save(session);
    }

    public Session addRecordingLink(Long id, String recordingLink) {
        Session session = getSessionById(id);
        session.setRecordingLink(recordingLink);
        return sessionRepository.save(session);
    }

    // ===== BOOKING =====
    public SessionBooking bookSession(Long sessionId, Long studentId) {
        Session session = getSessionById(sessionId);
        if (session.getStatus() == Session.SessionStatus.CLOSED ||
            session.getStatus() == Session.SessionStatus.COMPLETED ||
            session.getStatus() == Session.SessionStatus.CANCELLED ||
            session.getStatus() == Session.SessionStatus.MISSED) {
            throw new RuntimeException("Session is not open for booking. Status: " + session.getStatus());
        }
        if (bookingRepository.existsBySessionIdAndStudentId(sessionId, studentId)) {
            throw new RuntimeException("You have already booked this session");
        }
        SessionBooking booking = new SessionBooking();
        booking.setSessionId(sessionId);
        booking.setStudentId(studentId);
        booking.setStatus(BookingStatus.PENDING);
        return bookingRepository.save(booking);
    }

    // Mentor updates booking status for a specific student
    public SessionBooking updateBookingStatus(Long sessionId, Long studentId, BookingStatus newStatus) {
        SessionBooking booking = bookingRepository.findBySessionIdAndStudentId(sessionId, studentId)
            .orElseThrow(() -> new RuntimeException("Booking not found for session " + sessionId + " student " + studentId));
        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(newStatus);
        SessionBooking saved = bookingRepository.save(booking);

        // Notify student of status change
        if (oldStatus != newStatus) {
            notifyBookingStatusChange(sessionId, studentId, newStatus);
        }
        return saved;
    }

    public List<SessionBooking> getBookingsBySession(Long sessionId) {
        return bookingRepository.findBySessionId(sessionId);
    }

    public List<SessionBooking> getBookingsByStudent(Long studentId) {
        return bookingRepository.findByStudentId(studentId);
    }

    // ===== NOTIFICATIONS =====
    public void notifyMentor(Session session, Long mentorUserId) {
        try {
            Map<String, Object> mentorInfo = getUserInfo(mentorUserId);
            if (mentorInfo == null) return;
            Map<String, Object> p = new java.util.HashMap<>();
            p.put("mentorEmail", mentorInfo.get("email"));
            p.put("mentorName",  mentorInfo.get("fullName"));
            p.put("subject",     session.getSubject());
            p.put("startTime",   session.getStartTime().toString());
            p.put("meetingLink", session.getMeetingLink());
            restTemplate.postForObject(notificationUrl + "/api/notifications/session-created", p, Map.class);
        } catch (Exception e) {
            System.err.println("[SESSION] notifyMentor failed: " + e.getMessage());
        }
    }

    public void notifyStudentBooked(Session session, Long studentId, Long mentorUserId) {
        try {
            Map<String, Object> studentInfo = getUserInfo(studentId);
            Map<String, Object> mentorInfo  = getUserInfo(mentorUserId);
            if (studentInfo == null) return;

            String mentorName  = mentorInfo != null ? mentorInfo.getOrDefault("fullName", "Mentor").toString() : "Mentor";
            String mentorEmail = mentorInfo != null ? mentorInfo.getOrDefault("email", "").toString() : "";

            // In-app notification for student: booking is pending
            createInAppNotification(studentId,
                "Session Booked: " + session.getSubject(),
                "Your booking for \"" + session.getSubject() + "\" with " + mentorName + " is pending confirmation.",
                "INFO");

            // Email to student
            Map<String, Object> sp = new java.util.HashMap<>();
            sp.put("toEmail", studentInfo.get("email")); sp.put("studentName", studentInfo.get("fullName"));
            sp.put("mentorName", mentorName); sp.put("subject", session.getSubject());
            sp.put("startTime", session.getStartTime().toString()); sp.put("meetingLink", session.getMeetingLink());
            restTemplate.postForObject(notificationUrl + "/api/notifications/session-booked", sp, Map.class);

            // Email + in-app to mentor
            if (!mentorEmail.isEmpty()) {
                Map<String, Object> mp = new java.util.HashMap<>();
                mp.put("mentorEmail", mentorEmail); mp.put("mentorName", mentorName);
                mp.put("studentName", studentInfo.get("fullName")); mp.put("subject", session.getSubject());
                mp.put("startTime", session.getStartTime().toString()); mp.put("sessionId", session.getId());
                restTemplate.postForObject(notificationUrl + "/api/notifications/session-booked-mentor", mp, Map.class);
                createInAppNotification(mentorUserId,
                    "New Booking: " + session.getSubject(),
                    studentInfo.get("fullName") + " has booked your session. Please confirm or cancel.",
                    "INFO");
            }
        } catch (Exception e) {
            System.err.println("[SESSION] notifyStudentBooked failed: " + e.getMessage());
        }
    }

    private void notifyBookingStatusChange(Long sessionId, Long studentId, BookingStatus newStatus) {
        try {
            Session session = getSessionById(sessionId);
            Long mentorUserId = getMentorUserId(session.getMentorId());
            Map<String, Object> studentInfo = getUserInfo(studentId);
            Map<String, Object> mentorInfo  = getUserInfo(mentorUserId);
            if (studentInfo == null) return;

            String mentorName = mentorInfo != null ? mentorInfo.getOrDefault("fullName", "Mentor").toString() : "Mentor";

            if (newStatus == BookingStatus.CONFIRMED) {
                Map<String, Object> p = new java.util.HashMap<>();
                p.put("studentEmail", studentInfo.get("email")); p.put("studentName", studentInfo.get("fullName"));
                p.put("mentorName", mentorName); p.put("subject", session.getSubject());
                p.put("startTime", session.getStartTime().toString()); p.put("meetingLink", session.getMeetingLink());
                restTemplate.postForObject(notificationUrl + "/api/notifications/session-confirmed", p, Map.class);
                createInAppNotification(studentId,
                    "Booking Confirmed: " + session.getSubject(),
                    mentorName + " confirmed your booking. Join on " + session.getStartTime().toString(),
                    "SUCCESS");
            } else if (newStatus == BookingStatus.CANCELLED) {
                Map<String, Object> p = new java.util.HashMap<>();
                p.put("studentEmail", studentInfo.get("email")); p.put("studentName", studentInfo.get("fullName"));
                p.put("mentorName", mentorName); p.put("subject", session.getSubject());
                p.put("startTime", session.getStartTime().toString());
                restTemplate.postForObject(notificationUrl + "/api/notifications/session-cancelled", p, Map.class);
                createInAppNotification(studentId,
                    "Booking Cancelled: " + session.getSubject(),
                    mentorName + " cancelled your booking. Please book another session.",
                    "ERROR");
            }
        } catch (Exception e) {
            System.err.println("[SESSION] notifyBookingStatusChange failed: " + e.getMessage());
        }
    }

    // ===== SCHEDULED JOBS =====
    @Scheduled(fixedRate = 900000)
    public void checkExpiredSessions() {
        List<Session> expired = sessionRepository.findOverdueSessions(Session.SessionStatus.OPEN, LocalDateTime.now());
        for (Session session : expired) {
            session.setStatus(Session.SessionStatus.CLOSED);
            sessionRepository.save(session);
            System.out.println("[SESSION] Auto-closed expired session #" + session.getId());
        }
    }

    @Scheduled(fixedRate = 900000)
    public void checkMissedBookings() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(30);
        // Find OPEN/CLOSED sessions past start time that have CONFIRMED bookings
        List<Session> pastSessions = sessionRepository.findAll().stream()
            .filter(s -> s.getStartTime().isBefore(cutoff) &&
                (s.getStatus() == Session.SessionStatus.OPEN || s.getStatus() == Session.SessionStatus.CLOSED))
            .collect(java.util.stream.Collectors.toList());

        for (Session session : pastSessions) {
            List<SessionBooking> bookings = bookingRepository.findBySessionId(session.getId());
            boolean anyConfirmed = bookings.stream().anyMatch(b -> b.getStatus() == BookingStatus.CONFIRMED);
            if (!anyConfirmed) continue;

            Long mentorUserId = getMentorUserId(session.getMentorId());
            Map<String, Object> mentorInfo = getUserInfo(mentorUserId);
            String mentorName  = mentorInfo != null ? mentorInfo.getOrDefault("fullName", "Mentor").toString() : "Mentor";
            String mentorEmail = mentorInfo != null ? mentorInfo.getOrDefault("email", "").toString() : "";

            for (SessionBooking booking : bookings) {
                if (booking.getStatus() != BookingStatus.CONFIRMED) continue;
                booking.setStatus(BookingStatus.MISSED);
                bookingRepository.save(booking);
                try {
                    Map<String, Object> studentInfo = getUserInfo(booking.getStudentId());
                    if (studentInfo == null) continue;
                    // Notify student
                    Map<String, Object> sp = new java.util.HashMap<>();
                    sp.put("sessionId", session.getId()); sp.put("studentEmail", studentInfo.get("email"));
                    sp.put("studentName", studentInfo.get("fullName")); sp.put("mentorName", mentorName);
                    sp.put("subject", session.getSubject()); sp.put("startTime", session.getStartTime().toString());
                    restTemplate.postForObject(notificationUrl + "/api/notifications/session-missed-student", sp, Map.class);
                    createInAppNotification(booking.getStudentId(),
                        "Session Missed: " + session.getSubject(),
                        "You missed your session with " + mentorName, "WARNING");
                    // Notify mentor
                    createInAppNotification(mentorUserId,
                        "Student Did Not Join: " + session.getSubject(),
                        studentInfo.get("fullName") + " did not join the session.", "WARNING");
                    if (!mentorEmail.isEmpty()) {
                        Map<String, Object> mp = new java.util.HashMap<>();
                        mp.put("sessionId", session.getId()); mp.put("studentName", studentInfo.get("fullName"));
                        mp.put("mentorName", mentorName); mp.put("mentorEmail", mentorEmail);
                        mp.put("subject", session.getSubject()); mp.put("startTime", session.getStartTime().toString());
                        restTemplate.postForObject(notificationUrl + "/api/notifications/missed-session", mp, Map.class);
                    }
                } catch (Exception ignored) {}
            }
            // Mark session as MISSED if all confirmed bookings missed
            session.setStatus(Session.SessionStatus.MISSED);
            sessionRepository.save(session);
        }
    }
}
