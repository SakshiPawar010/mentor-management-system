package com.mentormanagement.sessionservice.repository;

import com.mentormanagement.sessionservice.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findByMentorId(Long mentorId);

    @Query("SELECT s FROM Session s WHERE s.status = :status AND s.startTime < :cutoff")
    List<Session> findOverdueSessions(@Param("status") Session.SessionStatus status, @Param("cutoff") LocalDateTime cutoff);
}
