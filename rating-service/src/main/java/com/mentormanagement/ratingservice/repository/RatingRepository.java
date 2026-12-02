package com.mentormanagement.ratingservice.repository;

import com.mentormanagement.ratingservice.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    List<Rating> findBySessionId(Long sessionId);
    List<Rating> findByMentorId(Long mentorId);
    Optional<Rating> findBySessionIdAndStudentId(Long sessionId, Long studentId);
    
    @Query("SELECT AVG(r.rating) FROM Rating r WHERE r.mentorId = :mentorId")
    Double findAverageRatingByMentorId(@org.springframework.data.repository.query.Param("mentorId") Long mentorId);
}
