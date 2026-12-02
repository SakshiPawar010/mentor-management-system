package com.mentormanagement.ratingservice.service;

import com.mentormanagement.ratingservice.entity.Rating;
import com.mentormanagement.ratingservice.repository.RatingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Service
public class RatingService {
    @Autowired
    private RatingRepository ratingRepository;

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String SESSION_SERVICE_URL = "http://localhost:8083";

    public Rating addRating(Long sessionId, Long studentId, Long mentorId, Integer rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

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
            throw new RuntimeException("Rating can only be submitted for COMPLETED sessions. Current status: " + status);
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
                throw new RuntimeException("You have not booked session #" + sessionId + ". Only students who attended can submit a rating.");
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Could not verify booking for session #" + sessionId);
        }

        // Check duplicate rating
        if (ratingRepository.findBySessionIdAndStudentId(sessionId, studentId).isPresent()) {
            throw new RuntimeException("You have already rated session #" + sessionId);
        }

        Rating ratingEntity = new Rating();
        ratingEntity.setSessionId(sessionId);
        ratingEntity.setStudentId(studentId);
        ratingEntity.setMentorId(mentorId);
        ratingEntity.setRating(rating);
        ratingEntity.setComment(comment);
        return ratingRepository.save(ratingEntity);
    }

    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    public List<Rating> getRatingsBySession(Long sessionId) {
        return ratingRepository.findBySessionId(sessionId);
    }

    public Double getAverageRatingByMentor(Long mentorId) {
        Double avg = ratingRepository.findAverageRatingByMentorId(mentorId);
        return avg != null ? avg : 0.0;
    }
}
