package com.mentormanagement.feedbackservice.service;

import com.mentormanagement.feedbackservice.entity.Feedback;
import com.mentormanagement.feedbackservice.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {
    @Autowired
    private FeedbackRepository feedbackRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String SESSION_SERVICE_URL = "http://localhost:8083";

    public Feedback addFeedback(Long sessionId, Long studentId, String feedbackMessage) {
        // Validate session exists
        Map session;
        try {
            session = restTemplate.getForObject(SESSION_SERVICE_URL + "/api/sessions/" + sessionId, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Session not found with ID: " + sessionId);
        }
        if (session == null) {
            throw new RuntimeException("Session not found with ID: " + sessionId);
        }

        // Validate session is COMPLETED
        String status = session.get("status") != null ? session.get("status").toString() : "";
        if (!"COMPLETED".equals(status)) {
            throw new RuntimeException("Feedback can only be submitted for COMPLETED sessions. Current status: " + status);
        }

        // Validate student actually booked this session
        try {
            List bookings = restTemplate.getForObject(
                SESSION_SERVICE_URL + "/api/sessions/" + sessionId + "/bookings", List.class);
            if (bookings == null || bookings.isEmpty()) {
                throw new RuntimeException("You have not booked session #" + sessionId);
            }
            boolean studentBooked = bookings.stream().anyMatch(b -> {
                Map booking = (Map) b;
                return String.valueOf(studentId).equals(String.valueOf(booking.get("studentId")));
            });
            if (!studentBooked) {
                throw new RuntimeException("You have not booked session #" + sessionId + ". Only students who attended can submit feedback.");
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Could not verify booking for session #" + sessionId);
        }

        // Check duplicate feedback
        if (feedbackRepository.findBySessionIdAndStudentId(sessionId, studentId).isPresent()) {
            throw new RuntimeException("You have already submitted feedback for session #" + sessionId);
        }

        Feedback feedback = new Feedback();
        feedback.setSessionId(sessionId);
        feedback.setStudentId(studentId);
        feedback.setFeedbackMessage(feedbackMessage);
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public List<Feedback> getFeedbackBySession(Long sessionId) {
        return feedbackRepository.findBySessionId(sessionId);
    }
}
