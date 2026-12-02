package com.mentormanagement.ratingservice.controller;

import com.mentormanagement.ratingservice.entity.Rating;
import com.mentormanagement.ratingservice.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/ratings")
public class RatingController {
    @Autowired
    private RatingService ratingService;
    
    @PostMapping
    public ResponseEntity<?> addRating(@RequestBody Map<String, Object> request) {
        try {
            Long sessionId = Long.valueOf(request.get("sessionId").toString());
            Long studentId = Long.valueOf(request.get("studentId").toString());
            Long mentorId = request.containsKey("mentorId") ? Long.valueOf(request.get("mentorId").toString()) : null;
            Integer rating = Integer.valueOf(request.get("rating").toString());
            String comment = request.containsKey("comment") ? request.get("comment").toString() : null;
            
            Rating ratingEntity = ratingService.addRating(sessionId, studentId, mentorId, rating, comment);
            return ResponseEntity.ok(Map.of("success", true, "ratingId", ratingEntity.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/{sessionId}")
    public ResponseEntity<?> addRatingBySession(@PathVariable Long sessionId, @RequestBody Map<String, Object> request) {
        try {
            Long studentId = Long.valueOf(request.get("studentId").toString());
            Long mentorId = request.containsKey("mentorId") ? Long.valueOf(request.get("mentorId").toString()) : null;
            Integer rating = Integer.valueOf(request.get("rating").toString());
            String comment = request.containsKey("comment") ? request.get("comment").toString() : null;
            
            Rating ratingEntity = ratingService.addRating(sessionId, studentId, mentorId, rating, comment);
            return ResponseEntity.ok(Map.of("success", true, "ratingId", ratingEntity.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getAllRatings() {
        return ResponseEntity.ok(ratingService.getAllRatings());
    }
    
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<?> getRatingsBySession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ratingService.getRatingsBySession(sessionId));
    }
    
    @GetMapping("/mentor/{mentorId}/average")
    public ResponseEntity<?> getMentorAverageRating(@PathVariable Long mentorId) {
        Double avg = ratingService.getAverageRatingByMentor(mentorId);
        return ResponseEntity.ok(Map.of("mentorId", mentorId, "averageRating", avg));
    }
}
