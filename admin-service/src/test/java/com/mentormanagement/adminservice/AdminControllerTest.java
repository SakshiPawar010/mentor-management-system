package com.mentormanagement.adminservice;

import com.mentormanagement.adminservice.client.*;
import com.mentormanagement.adminservice.controller.AdminController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock private StudentServiceClient studentService;
    @Mock private MentorServiceClient mentorService;
    @Mock private FeedbackServiceClient feedbackService;
    @Mock private RatingServiceClient ratingService;
    @Mock private ReportServiceClient reportService;
    @Mock private UserServiceClient userService;

    @InjectMocks
    private AdminController adminController;

    private List<Map<String, Object>> sampleStudents;
    private List<Map<String, Object>> sampleMentors;

    @BeforeEach
    void setUp() {
        sampleStudents = List.of(
                Map.of("id", 1, "userId", 10, "course", "CS"),
                Map.of("id", 2, "userId", 11, "course", "IT")
        );
        sampleMentors = List.of(
                Map.of("id", 1, "userId", 20, "expertise", "Java")
        );
    }

    // --- getStudentCount ---

    @Test
    void getStudentCount_success_returnsCountAndList() {
        when(studentService.getAllStudents()).thenReturn(sampleStudents);

        ResponseEntity<?> response = adminController.getStudentCount();

        assertEquals(200, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(2, body.get("count"));
    }

    @Test
    void getStudentCount_serviceDown_returns500() {
        when(studentService.getAllStudents()).thenThrow(new RuntimeException("Connection refused"));

        ResponseEntity<?> response = adminController.getStudentCount();

        assertEquals(500, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertTrue(body.get("error").toString().contains("student-service"));
    }

    // --- getMentorCount ---

    @Test
    void getMentorCount_success_returnsCountAndList() {
        when(mentorService.getAllMentors()).thenReturn(sampleMentors);

        ResponseEntity<?> response = adminController.getMentorCount();

        assertEquals(200, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(1, body.get("count"));
    }

    @Test
    void getMentorCount_serviceDown_returns500() {
        when(mentorService.getAllMentors()).thenThrow(new RuntimeException("Connection refused"));

        ResponseEntity<?> response = adminController.getMentorCount();

        assertEquals(500, response.getStatusCode().value());
    }

    // --- getAllFeedback ---

    @Test
    void getAllFeedback_success_returnsData() {
        when(feedbackService.getAllFeedback()).thenReturn(List.of(Map.of("id", 1)));

        ResponseEntity<?> response = adminController.getAllFeedback();

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    @Test
    void getAllFeedback_serviceDown_returns500() {
        when(feedbackService.getAllFeedback()).thenThrow(new RuntimeException("Down"));

        ResponseEntity<?> response = adminController.getAllFeedback();

        assertEquals(500, response.getStatusCode().value());
    }

    // --- getAllRatings ---

    @Test
    void getAllRatings_success_returnsData() {
        when(ratingService.getAllRatings()).thenReturn(List.of(Map.of("id", 1, "rating", 5)));

        ResponseEntity<?> response = adminController.getAllRatings();

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    @Test
    void getAllRatings_serviceDown_returns500() {
        when(ratingService.getAllRatings()).thenThrow(new RuntimeException("Down"));

        ResponseEntity<?> response = adminController.getAllRatings();

        assertEquals(500, response.getStatusCode().value());
    }

    // --- deleteStudent ---

    @Test
    void deleteStudent_success_returnsOk() {
        doNothing().when(studentService).deleteStudent(1L);

        ResponseEntity<?> response = adminController.deleteStudent(1L);

        assertEquals(200, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(true, body.get("success"));
    }

    @Test
    void deleteStudent_failure_returns500() {
        doThrow(new RuntimeException("Not found")).when(studentService).deleteStudent(99L);

        ResponseEntity<?> response = adminController.deleteStudent(99L);

        assertEquals(500, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(false, body.get("success"));
    }

    // --- deleteMentor ---

    @Test
    void deleteMentor_success_returnsOk() {
        doNothing().when(mentorService).deleteMentor(1L);

        ResponseEntity<?> response = adminController.deleteMentor(1L);

        assertEquals(200, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(true, body.get("success"));
    }

    @Test
    void deleteMentor_failure_returns500() {
        doThrow(new RuntimeException("Not found")).when(mentorService).deleteMentor(99L);

        ResponseEntity<?> response = adminController.deleteMentor(99L);

        assertEquals(500, response.getStatusCode().value());
    }

    // --- getUserDetails ---

    @Test
    void getUserDetails_success_returnsUser() {
        when(userService.getUserById(1L)).thenReturn(Map.of("id", 1, "username", "admin"));

        ResponseEntity<?> response = adminController.getUserDetails(1L);

        assertEquals(200, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals("admin", body.get("username"));
    }

    @Test
    void getUserDetails_failure_returns500() {
        when(userService.getUserById(99L)).thenThrow(new RuntimeException("Not found"));

        ResponseEntity<?> response = adminController.getUserDetails(99L);

        assertEquals(500, response.getStatusCode().value());
    }
}
