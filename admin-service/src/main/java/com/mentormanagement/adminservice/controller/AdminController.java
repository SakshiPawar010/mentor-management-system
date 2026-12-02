package com.mentormanagement.adminservice.controller;

import com.mentormanagement.adminservice.client.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final StudentServiceClient studentService;
    private final MentorServiceClient mentorService;
    private final FeedbackServiceClient feedbackService;
    private final RatingServiceClient ratingService;
    private final ReportServiceClient reportService;
    private final UserServiceClient userService;

    public AdminController(StudentServiceClient studentService,
                           MentorServiceClient mentorService,
                           FeedbackServiceClient feedbackService,
                           RatingServiceClient ratingService,
                           ReportServiceClient reportService,
                           UserServiceClient userService) {
        this.studentService  = studentService;
        this.mentorService   = mentorService;
        this.feedbackService = feedbackService;
        this.ratingService   = ratingService;
        this.reportService   = reportService;
        this.userService     = userService;
    }

    @GetMapping("/students/count")
    public ResponseEntity<?> getStudentCount() {
        try {
            List<Map<String, Object>> students = studentService.getAllStudents();
            if (students == null) students = List.of();
            return ResponseEntity.ok(Map.of("count", students.size(), "students", students));
        } catch (Exception e) {
            logger.error("Failed to fetch students from student-service", e);
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to connect to student-service: " + e.getMessage(),
                "count", 0, "students", List.of()
            ));
        }
    }

    @GetMapping("/mentors/count")
    public ResponseEntity<?> getMentorCount() {
        try {
            List<Map<String, Object>> mentors = mentorService.getAllMentors();
            if (mentors == null) mentors = List.of();
            return ResponseEntity.ok(Map.of("count", mentors.size(), "mentors", mentors));
        } catch (Exception e) {
            logger.error("Failed to fetch mentors from mentor-service", e);
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to connect to mentor-service: " + e.getMessage(),
                "count", 0, "mentors", List.of()
            ));
        }
    }

    @GetMapping("/feedback")
    public ResponseEntity<?> getAllFeedback() {
        try {
            Object feedback = feedbackService.getAllFeedback();
            return ResponseEntity.ok(feedback);
        } catch (Exception e) {
            logger.error("Failed to fetch feedback from feedback-service", e);
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to connect to feedback-service: " + e.getMessage(),
                "feedback", List.of()
            ));
        }
    }

    @GetMapping("/ratings")
    public ResponseEntity<?> getAllRatings() {
        try {
            Object ratings = ratingService.getAllRatings();
            return ResponseEntity.ok(ratings);
        } catch (Exception e) {
            logger.error("Failed to fetch ratings from rating-service", e);
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to connect to rating-service: " + e.getMessage(),
                "ratings", List.of()
            ));
        }
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        try {
            studentService.deleteStudent(id);
            return ResponseEntity.ok(Map.of("success", true,
                "message", "Student and associated user account deleted successfully"));
        } catch (Exception e) {
            logger.error("Failed to delete student with ID: {}", id, e);
            return ResponseEntity.status(500).body(Map.of("success", false,
                "message", "Failed to delete student: " + e.getMessage()));
        }
    }

    @DeleteMapping("/mentors/{id}")
    public ResponseEntity<?> deleteMentor(@PathVariable Long id) {
        try {
            mentorService.deleteMentor(id);
            return ResponseEntity.ok(Map.of("success", true,
                "message", "Mentor and associated user account deleted successfully"));
        } catch (Exception e) {
            logger.error("Failed to delete mentor with ID: {}", id, e);
            return ResponseEntity.status(500).body(Map.of("success", false,
                "message", "Failed to delete mentor: " + e.getMessage()));
        }
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserDetails(@PathVariable Long id) {
        try {
            Map<String, Object> user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            logger.error("Failed to fetch user with ID: {}", id, e);
            return ResponseEntity.status(500).body(Map.of(
                "error", "Failed to fetch user: " + e.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/reports/mentor/{mentorId}")
    public ResponseEntity<byte[]> getMentorReport(@PathVariable Long mentorId,
                                                   @RequestParam(defaultValue = "0") int month,
                                                   @RequestParam(defaultValue = "0") int year) {
        try {
            byte[] excel = reportService.getMentorMonthlyReport(mentorId, month, year).getBody();
            String filename = "mentor_" + mentorId + "_report_" + year + "_" + String.format("%02d", month) + ".xlsx";
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(excel);
        } catch (Exception e) {
            logger.error("Failed to generate report: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        Map<String, Object> health = new java.util.HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", java.time.LocalDateTime.now());
        Map<String, String> services = new java.util.HashMap<>();
        try { studentService.getAllStudents();  services.put("student-service",  "UP"); } catch (Exception e) { services.put("student-service",  "DOWN: " + e.getMessage()); }
        try { mentorService.getAllMentors();    services.put("mentor-service",   "UP"); } catch (Exception e) { services.put("mentor-service",   "DOWN: " + e.getMessage()); }
        try { feedbackService.getAllFeedback(); services.put("feedback-service", "UP"); } catch (Exception e) { services.put("feedback-service", "DOWN: " + e.getMessage()); }
        try { ratingService.getAllRatings();    services.put("rating-service",   "UP"); } catch (Exception e) { services.put("rating-service",   "DOWN: " + e.getMessage()); }
        health.put("services", services);
        return ResponseEntity.ok(health);
    }
}
