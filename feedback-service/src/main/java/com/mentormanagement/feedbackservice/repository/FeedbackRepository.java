package com.mentormanagement.feedbackservice.repository;

import com.mentormanagement.feedbackservice.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    List<Feedback> findBySessionId(Long sessionId);
    Optional<Feedback> findBySessionIdAndStudentId(Long sessionId, Long studentId);
}
