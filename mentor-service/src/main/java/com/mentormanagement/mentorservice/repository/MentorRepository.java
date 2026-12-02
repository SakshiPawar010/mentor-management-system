package com.mentormanagement.mentorservice.repository;

import com.mentormanagement.mentorservice.entity.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MentorRepository extends JpaRepository<Mentor, Long> {
    Optional<Mentor> findByUserId(Long userId);
}