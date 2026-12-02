package com.mentormanagement.mentorservice.service;

import com.mentormanagement.mentorservice.entity.Mentor;
import com.mentormanagement.mentorservice.repository.MentorRepository;
import com.mentormanagement.mentorservice.client.UserServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class MentorService {
    
    @Autowired
    private MentorRepository mentorRepository;
    
    @Autowired
    private UserServiceClient userServiceClient;
    
    public Mentor registerMentor(String username, String password, String email, 
                               String fullName, String expertise, String experience) {
        Map<String, String> userRequest = Map.of(
            "username", username,
            "password", password,
            "email", email,
            "fullName", fullName,
            "role", "MENTOR"
        );
        
        Map<String, Object> userResponse = userServiceClient.registerUser(userRequest);
        if (!(Boolean) userResponse.get("success")) {
            throw new RuntimeException("Failed to create user");
        }
        
        Long userId = ((Number) userResponse.get("userId")).longValue();
        Mentor mentor = new Mentor(userId, expertise, experience);
        return mentorRepository.save(mentor);
    }
    
    public Mentor getMentorByUserId(Long userId) {
        return mentorRepository.findByUserId(userId).orElse(null);
    }
    
    public List<Mentor> getAllMentors() {
        return mentorRepository.findAll();
    }
    
    public void deleteMentor(Long mentorId) {
        try {
            // First, get the mentor to find the associated userId
            Optional<Mentor> mentorOpt = mentorRepository.findById(mentorId);
            if (mentorOpt.isPresent()) {
                Mentor mentor = mentorOpt.get();
                Long userId = mentor.getUserId();
                
                System.out.println("[MENTOR-SERVICE] Deleting mentor ID: " + mentorId + " with userId: " + userId);
                
                // Delete the mentor record first
                mentorRepository.deleteById(mentorId);
                System.out.println("[MENTOR-SERVICE] Deleted mentor record with ID: " + mentorId);
                
                // Delete the associated user record
                try {
                    org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
                    restTemplate.delete("http://localhost:8081/api/users/" + userId);
                    System.out.println("[MENTOR-SERVICE] Deleted user record with ID: " + userId);
                } catch (Exception e) {
                    System.err.println("[MENTOR-SERVICE] Failed to delete user record: " + e.getMessage());
                    // Log the error but don't fail the operation as mentor is already deleted
                }
                
                // TODO: Add cleanup for related data like:
                // - Sessions created by this mentor
                // - Session notes created by this mentor
                // - Ratings received by this mentor
                
            } else {
                throw new RuntimeException("Mentor not found with ID: " + mentorId);
            }
        } catch (Exception e) {
            System.err.println("[MENTOR-SERVICE] Error deleting mentor: " + e.getMessage());
            throw new RuntimeException("Failed to delete mentor: " + e.getMessage());
        }
    }
    
    public Mentor createMentor(Long userId, String expertise, String experience) {
        // Check if mentor already exists with this userId
        Optional<Mentor> existingMentor = mentorRepository.findByUserId(userId);
        if (existingMentor.isPresent()) {
            throw new RuntimeException("Mentor already exists with userId: " + userId);
        }
        
        Mentor mentor = new Mentor(userId, expertise, experience);
        return mentorRepository.save(mentor);
    }
    
    public Mentor getMentorById(Long id) {
        return mentorRepository.findById(id).orElse(null);
    }
    
    public Mentor updateMentor(Long id, String expertise, String experience, String bio) {
        Mentor mentor = mentorRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Mentor not found"));
        
        if (expertise != null) mentor.setExpertise(expertise);
        if (experience != null) mentor.setExperience(experience);
        if (bio != null) mentor.setBio(bio);
        
        return mentorRepository.save(mentor);
    }
}