package com.mentormanagement.studentservice.repository;

import com.mentormanagement.studentservice.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    
    // Use the default findAll() method instead of custom query
    @Override
    List<Student> findAll();
}