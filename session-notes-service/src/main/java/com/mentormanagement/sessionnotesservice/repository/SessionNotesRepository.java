package com.mentormanagement.sessionnotesservice.repository;

import com.mentormanagement.sessionnotesservice.entity.SessionNotes;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SessionNotesRepository extends JpaRepository<SessionNotes, Long> {
    Optional<SessionNotes> findBySessionId(Long sessionId);
}
