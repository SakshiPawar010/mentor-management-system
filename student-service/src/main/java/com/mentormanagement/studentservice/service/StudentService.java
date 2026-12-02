package com.mentormanagement.studentservice.service;

import com.mentormanagement.studentservice.entity.Student;
import com.mentormanagement.studentservice.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class StudentService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    private RestTemplate restTemplate = new RestTemplate();
    
    public Student registerStudent(String username, String password, String email, 
                                 String fullName, String course, String year) {
        Map<String, String> userRequest = Map.of(
            "username", username,
            "password", password,
            "email", email,
            "fullName", fullName,
            "role", "STUDENT"
        );
        
        try {
            Map<String, Object> userResponse = restTemplate.postForObject(
                "http://localhost:8081/api/users/register", 
                userRequest, 
                Map.class
            );
            
            if (userResponse != null && (Boolean) userResponse.get("success")) {
                Long userId = ((Number) userResponse.get("userId")).longValue();
                Student student = new Student(userId, course, year);
                return studentRepository.save(student);
            } else {
                throw new RuntimeException("Failed to create user");
            }
        } catch (Exception e) {
            throw new RuntimeException("Error registering student: " + e.getMessage());
        }
    }
    
    public List<Student> getAllStudents() {
        List<Student> students = studentRepository.findAll();
        System.out.println("[DEBUG] Found " + students.size() + " students in database");
        return students;
    }
    
    public Student createStudent(Long userId, String course, String year) {
        // Check if student already exists with this userId
        Optional<Student> existingStudent = studentRepository.findByUserId(userId);
        if (existingStudent.isPresent()) {
            throw new RuntimeException("Student already exists with userId: " + userId);
        }
        
        Student student = new Student(userId, course, year);
        return studentRepository.save(student);
    }
    
    public Student saveStudent(Student student) {
        return studentRepository.save(student);
    }
    
    public void deleteStudent(Long id) {
        try {
            // First, get the student to find the associated userId
            Optional<Student> studentOpt = studentRepository.findById(id);
            if (studentOpt.isPresent()) {
                Student student = studentOpt.get();
                Long userId = student.getUserId();
                
                System.out.println("[STUDENT-SERVICE] Deleting student ID: " + id + " with userId: " + userId);
                
                // Delete the student record first
                studentRepository.deleteById(id);
                System.out.println("[STUDENT-SERVICE] Deleted student record with ID: " + id);
                
                // Delete the associated user record
                try {
                    restTemplate.delete("http://localhost:8081/api/users/" + userId);
                    System.out.println("[STUDENT-SERVICE] Deleted user record with ID: " + userId);
                } catch (Exception e) {
                    System.err.println("[STUDENT-SERVICE] Failed to delete user record: " + e.getMessage());
                    // Log the error but don't fail the operation as student is already deleted
                }
                
                // TODO: Add cleanup for related data like:
                // - Session bookings
                // - Feedback submitted by this student
                // - Ratings given by this student
                
            } else {
                throw new RuntimeException("Student not found with ID: " + id);
            }
        } catch (Exception e) {
            System.err.println("[STUDENT-SERVICE] Error deleting student: " + e.getMessage());
            throw new RuntimeException("Failed to delete student: " + e.getMessage());
        }
    }
}