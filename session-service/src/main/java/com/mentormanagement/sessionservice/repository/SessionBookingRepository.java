package com.mentormanagement.sessionservice.repository;

import com.mentormanagement.sessionservice.entity.SessionBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SessionBookingRepository extends JpaRepository<SessionBooking, Long> {
    List<SessionBooking> findByStudentId(Long studentId);
    List<SessionBooking> findBySessionId(Long sessionId);
    Optional<SessionBooking> findBySessionIdAndStudentId(Long sessionId, Long studentId);
    boolean existsBySessionIdAndStudentId(Long sessionId, Long studentId);
}
