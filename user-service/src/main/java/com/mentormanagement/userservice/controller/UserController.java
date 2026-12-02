package com.mentormanagement.userservice.controller;

import com.mentormanagement.userservice.entity.User;
import com.mentormanagement.userservice.service.UserService;
import com.mentormanagement.userservice.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> request) {
        logger.info("Registration request received for username: {}", request.get("username"));
        User user = userService.createUser(
            request.get("username"),
            request.get("password"),
            request.get("email"),
            request.get("fullName"),
            User.Role.valueOf(request.get("role")),
            request.get("expertise"),
            request.get("experience"),
            request.get("course"),
            request.get("year")
        );
        logger.info("User registered successfully with ID: {}", user.getId());
        return ResponseEntity.ok(Map.of("success", true, "userId", user.getId()));
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        logger.info("Login request received for username: {}", request.get("username"));
        User user = userService.authenticate(request.get("username"), request.get("password"));
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().toString(), user.getId());
        logger.info("User logged in successfully: {}", user.getUsername());
        return ResponseEntity.ok(Map.of(
            "success", true,
            "token", token,
            "userId", user.getId(),
            "role", user.getRole(),
            "fullName", user.getFullName()
        ));
    }
    
    // Internal endpoint - get user email by userId
    @GetMapping("/{id}/email")
    public ResponseEntity<?> getUserEmail(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            return ResponseEntity.ok(Map.of("email", user.getEmail(), "fullName", user.getFullName()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Internal endpoint - returns all admin emails for notifications
    @GetMapping("/admins/emails")
    public ResponseEntity<?> getAdminEmails() {
        List<String> emails = userService.getUsersByRole(User.Role.ADMIN)
            .stream().map(User::getEmail).collect(Collectors.toList());
        return ResponseEntity.ok(emails);
    }

    // Internal endpoint - delete user by ID (called by admin service)
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            logger.info("Delete request received for user ID: {}", id);
            userService.deleteUser(id);
            logger.info("User deleted successfully with ID: {}", id);
            return ResponseEntity.ok(Map.of("success", true, "message", "User deleted successfully"));
        } catch (Exception e) {
            logger.error("Failed to delete user with ID: {}", id, e);
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Internal endpoint - get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            User user = userService.findById(id);
            return ResponseEntity.ok(Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "fullName", user.getFullName(),
                "role", user.getRole()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Internal endpoint - get all users by role (for debugging)
    @GetMapping("/role/{role}")
    public ResponseEntity<?> getUsersByRole(@PathVariable String role) {
        try {
            logger.info("Fetching users with role: {}", role);
            List<User> users = userService.getUsersByRole(User.Role.valueOf(role.toUpperCase()));
            
            List<Map<String, Object>> userList = users.stream()
                .map(user -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", user.getId());
                    map.put("username", user.getUsername());
                    map.put("email", user.getEmail());
                    map.put("fullName", user.getFullName());
                    map.put("role", user.getRole().toString());
                    return map;
                })
                .collect(Collectors.toList());
            
            logger.info("Found {} users with role {}", userList.size(), role);
            return ResponseEntity.ok(Map.of(
                "count", userList.size(),
                "users", userList
            ));
        } catch (Exception e) {
            logger.error("Failed to fetch users by role: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Internal endpoint - sync orphaned users (create missing profiles)
    @PostMapping("/sync-profiles")
    public ResponseEntity<?> syncUserProfiles() {
        try {
            logger.info("Starting user profile sync process");
            
            // Get all STUDENT users
            List<User> studentUsers = userService.getUsersByRole(User.Role.STUDENT);
            logger.info("Found {} users with STUDENT role", studentUsers.size());
            
            int created = 0;
            int errors = 0;
            
            for (User user : studentUsers) {
                try {
                    // Try to create student profile
                    Map<String, Object> studentData = new java.util.HashMap<>();
                    studentData.put("userId", user.getId());
                    studentData.put("course", "Not Specified");
                    studentData.put("year", "Not Specified");
                    
                    org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
                    restTemplate.postForObject("http://localhost:8082/api/students/create", studentData, Map.class);
                    created++;
                    logger.info("Created student profile for user ID: {}", user.getId());
                } catch (Exception e) {
                    if (e.getMessage().contains("already exists")) {
                        logger.info("Student profile already exists for user ID: {}", user.getId());
                    } else {
                        errors++;
                        logger.error("Failed to create student profile for user ID: {}, error: {}", user.getId(), e.getMessage());
                    }
                }
            }
            
            // Get all MENTOR users
            List<User> mentorUsers = userService.getUsersByRole(User.Role.MENTOR);
            logger.info("Found {} users with MENTOR role", mentorUsers.size());
            
            for (User user : mentorUsers) {
                try {
                    // Try to create mentor profile
                    Map<String, Object> mentorData = new java.util.HashMap<>();
                    mentorData.put("userId", user.getId());
                    mentorData.put("expertise", "Not Specified");
                    mentorData.put("experience", "Not Specified");
                    
                    org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();
                    restTemplate.postForObject("http://localhost:8084/api/mentors/create", mentorData, Map.class);
                    created++;
                    logger.info("Created mentor profile for user ID: {}", user.getId());
                } catch (Exception e) {
                    if (e.getMessage().contains("already exists")) {
                        logger.info("Mentor profile already exists for user ID: {}", user.getId());
                    } else {
                        errors++;
                        logger.error("Failed to create mentor profile for user ID: {}, error: {}", user.getId(), e.getMessage());
                    }
                }
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Profile sync completed",
                "profilesCreated", created,
                "errors", errors,
                "totalStudentUsers", studentUsers.size(),
                "totalMentorUsers", mentorUsers.size()
            ));
            
        } catch (Exception e) {
            logger.error("Profile sync failed: {}", e.getMessage());
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "message", "Profile sync failed: " + e.getMessage()
            ));
        }
    }

}