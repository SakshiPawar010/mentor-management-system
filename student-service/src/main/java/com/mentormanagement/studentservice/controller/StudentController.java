package com.mentormanagement.studentservice.controller;

import com.mentormanagement.studentservice.service.InterviewPrepService;
import com.mentormanagement.studentservice.entity.Student;
import com.mentormanagement.studentservice.service.StudentService;
import com.mentormanagement.studentservice.client.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/students")
public class StudentController {
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private MentorServiceClient mentorClient;
    
    @Autowired
    private RatingServiceClient ratingClient;
    
    @Autowired
    private SessionServiceClient sessionClient;
    
    @Autowired
    private FeedbackServiceClient feedbackClient;
    
    @Autowired
    private SessionNotesServiceClient sessionNotesClient;
    
    @Autowired
    private InterviewPrepService interviewPrepService;

    @Autowired
    private com.mentormanagement.studentservice.util.JwtUtil jwtUtil;
    
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        try {
            List<Map<String, Object>> mentors = mentorClient.getAllMentors();
            
            for (Map<String, Object> mentor : mentors) {
                try {
                    Long mentorId = Long.valueOf(mentor.get("id").toString());
                    Map<String, Object> ratingData = ratingClient.getMentorAverageRating(mentorId);
                    mentor.put("averageRating", ratingData.getOrDefault("averageRating", 0.0));
                } catch (Exception e) {
                    mentor.put("averageRating", 0.0);
                }
            }
            
            mentors.sort((m1, m2) -> Double.compare(
                Double.parseDouble(m2.getOrDefault("averageRating", 0.0).toString()),
                Double.parseDouble(m1.getOrDefault("averageRating", 0.0).toString())
            ));
            
            List<Map<String, Object>> sessions = sessionClient.getAllSessions();
            
            return ResponseEntity.ok(Map.of(
                "mentors", mentors,
                "sessions", sessions
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "error", e.getMessage(),
                "mentors", List.of(),
                "sessions", List.of()
            ));
        }
    }
    
    @GetMapping("/mentors")
    public ResponseEntity<?> browseMentors(@RequestParam(required = false) String expertise) {
        try {
            List<Map<String, Object>> mentors = mentorClient.getAllMentors();
            
            // Filter by expertise if provided
            if (expertise != null && !expertise.isEmpty()) {
                mentors = mentors.stream()
                    .filter(m -> m.get("expertise") != null && 
                            m.get("expertise").toString().toLowerCase().contains(expertise.toLowerCase()))
                    .collect(Collectors.toList());
            }
            
            return ResponseEntity.ok(Map.of(
                "mentors", mentors,
                "totalCount", mentors.size()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "error", e.getMessage(),
                "mentors", List.of(),
                "totalCount", 0
            ));
        }
    }
    
    @GetMapping("/mentors/{mentorId}")
    public ResponseEntity<?> getMentorDetails(@PathVariable Long mentorId) {
        try {
            System.out.println("[STUDENT] Fetching mentor details for ID: " + mentorId);
            Map<String, Object> mentor = mentorClient.getMentorById(mentorId);
            System.out.println("[STUDENT] Mentor data received: " + mentor);
            
            if (mentor == null || mentor.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Mentor not found"
                ));
            }
            
            // Add average rating
            try {
                Map<String, Object> ratingData = ratingClient.getMentorAverageRating(mentorId);
                mentor.put("averageRating", ratingData.getOrDefault("averageRating", 0.0));
            } catch (Exception e) {
                System.err.println("[STUDENT] Failed to get rating: " + e.getMessage());
                mentor.put("averageRating", 0.0);
            }
            
            return ResponseEntity.ok(mentor);
        } catch (Exception e) {
            System.err.println("[STUDENT ERROR] " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Mentor not found: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/feedback")
    public ResponseEntity<?> submitFeedback(@RequestBody Map<String, Object> request) {
        try {
            return ResponseEntity.ok(feedbackClient.submitFeedback(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @PostMapping("/rating")
    public ResponseEntity<?> submitRating(@RequestBody Map<String, Object> request) {
        try {
            return ResponseEntity.ok(ratingClient.submitRating(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // Get session notes for a specific session
    @GetMapping("/session-notes/{sessionId}")
    public ResponseEntity<?> getSessionNotes(@PathVariable Long sessionId) {
        try {
            Map<String, Object> notes = sessionNotesClient.getSessionNotes(sessionId);
            return ResponseEntity.ok(notes);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Failed to fetch session notes: " + e.getMessage()
            ));
        }
    }
    
    // Internal endpoint - called by User Service when STUDENT registers
    @PostMapping("/create")
    public ResponseEntity<?> createStudent(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.valueOf(request.get("userId").toString());
            String course = request.get("course") != null ? request.get("course").toString() : null;
            String year = request.get("year") != null ? request.get("year").toString() : null;
            
            Student student = studentService.createStudent(userId, course, year);
            return ResponseEntity.ok(Map.of("success", true, "studentId", student.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // Internal endpoint - called by Admin Service to get all students
    @GetMapping
    public ResponseEntity<?> getAllStudents() {
        try {
            System.out.println("[CONTROLLER] getAllStudents() called");
            List<Student> students = studentService.getAllStudents();
            System.out.println("[CONTROLLER] Service returned " + students.size() + " students");
            
            // Manual conversion to ensure JSON serialization
            List<Map<String, Object>> studentList = students.stream()
                .map(s -> {
                    Map<String, Object> map = new java.util.HashMap<>();
                    map.put("id", s.getId());
                    map.put("userId", s.getUserId());
                    map.put("course", s.getCourse());
                    map.put("year", s.getYear());
                    System.out.println("[CONTROLLER] Student: " + map);
                    return map;
                })
                .collect(Collectors.toList());
            
            System.out.println("[CONTROLLER] Returning " + studentList.size() + " students as JSON");
            return ResponseEntity.ok(studentList);
        } catch (Exception e) {
            System.err.println("[CONTROLLER ERROR] " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to fetch students: " + e.getMessage(),
                "students", List.of()
            ));
        }
    }
    
    // Internal endpoint - called by Admin Service to delete student
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Student deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Failed to delete student: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/interview-prep")
    public ResponseEntity<?> interviewPrep(@RequestBody Map<String, String> request) {
        try {
            String topic = request.getOrDefault("topic", "General");
            String question = request.get("question");
            if (question == null || question.isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Question is required"));
            }
            String answer = interviewPrepService.askQuestion(topic, question);
            return ResponseEntity.ok(Map.of("success", true, "topic", topic, "question", question, "answer", answer));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Update student profile (course and year)
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestHeader("Authorization") String authHeader,
                                           @RequestBody Map<String, String> request) {
        try {
            String token = authHeader.substring(7);
            Long userId = jwtUtil.extractUserId(token);
            
            Student student = studentService.getAllStudents().stream()
                .filter(s -> s.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Student profile not found"));
            
            if (request.containsKey("course")) {
                student.setCourse(request.get("course"));
            }
            if (request.containsKey("year")) {
                student.setYear(request.get("year"));
            }
            
            Student updated = studentService.saveStudent(student);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "student", Map.of(
                    "id", updated.getId(),
                    "userId", updated.getUserId(),
                    "course", updated.getCourse(),
                    "year", updated.getYear()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }
}