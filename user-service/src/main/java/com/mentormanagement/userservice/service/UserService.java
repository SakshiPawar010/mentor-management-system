package com.mentormanagement.userservice.service;

import com.mentormanagement.userservice.entity.User;
import com.mentormanagement.userservice.repository.UserRepository;
import com.mentormanagement.userservice.exception.UserNotFoundException;
import com.mentormanagement.userservice.exception.InvalidCredentialsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    private RestTemplate restTemplate = new RestTemplate();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Value("${student.service.url:http://localhost:8082}")
    private String studentServiceUrl;

    @Value("${mentor.service.url:http://localhost:8084}")
    private String mentorServiceUrl;
    
    public User createUser(String username, String password, String email, String fullName, User.Role role, 
                          String expertise, String experience, String course, String year) {
        logger.info("Creating user with username: {}", username);
        if (userRepository.existsByUsername(username)) {
            logger.error("Username already exists: {}", username);
            throw new RuntimeException("Username already exists");
        }
        User user = new User(username, passwordEncoder.encode(password), email, fullName, role);
        User savedUser = userRepository.save(user);
        logger.info("User created successfully with ID: {}", savedUser.getId());
        
        // Auto-create entry in Student/Mentor service based on role
        if (role == User.Role.STUDENT) {
            createStudentEntry(savedUser, course, year);
        } else if (role == User.Role.MENTOR) {
            createMentorEntry(savedUser, expertise, experience);
        }
        
        return savedUser;
    }
    
    private void createStudentEntry(User user, String course, String year) {
        try {
            Map<String, Object> studentData = new java.util.HashMap<>();
            studentData.put("userId", user.getId());
            studentData.put("course", course);
            studentData.put("year", year);
            
            restTemplate.postForObject(studentServiceUrl + "/api/students/create", studentData, Map.class);
            logger.info("Student entry created for user ID: {}", user.getId());
        } catch (Exception e) {
            logger.error("Failed to create student entry: {}", e.getMessage());
        }
    }
    
    private void createMentorEntry(User user, String expertise, String experience) {
        try {
            Map<String, Object> mentorData = new java.util.HashMap<>();
            mentorData.put("userId", user.getId());
            mentorData.put("expertise", expertise);
            mentorData.put("experience", experience);
            
            restTemplate.postForObject(mentorServiceUrl + "/api/mentors/create", mentorData, Map.class);
            logger.info("Mentor entry created for user ID: {}", user.getId());
        } catch (Exception e) {
            logger.error("Failed to create mentor entry: {}", e.getMessage());
        }
    }
    
    public User authenticate(String username, String password) {
        logger.info("Authenticating user: {}", username);
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> {
                logger.error("User not found: {}", username);
                return new InvalidCredentialsException("Invalid credentials");
            });
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            logger.error("Invalid password for user: {}", username);
            throw new InvalidCredentialsException("Invalid credentials");
        }
        logger.info("User authenticated successfully: {}", username);
        return user;
    }
    
    public User findById(Long id) {
        logger.info("Finding user by ID: {}", id);
        return userRepository.findById(id)
            .orElseThrow(() -> {
                logger.error("User not found with ID: {}", id);
                return new UserNotFoundException("User not found with ID: " + id);
            });
    }
    
    public List<User> findAll() {
        logger.info("Fetching all users");
        return userRepository.findAll();
    }
    
    public void deleteUser(Long id) {
        logger.info("Deleting user with ID: {}", id);
        userRepository.deleteById(id);
        logger.info("User deleted successfully with ID: {}", id);
    }
    
    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }
}