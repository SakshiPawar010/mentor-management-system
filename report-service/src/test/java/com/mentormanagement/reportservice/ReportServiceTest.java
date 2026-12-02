package com.mentormanagement.reportservice;

import com.mentormanagement.reportservice.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @InjectMocks
    private ReportService reportService;

    @Mock
    private RestTemplate restTemplate;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(reportService, "sessionServiceUrl", "http://localhost:8083");
        ReflectionTestUtils.setField(reportService, "feedbackServiceUrl", "http://localhost:8085");
        ReflectionTestUtils.setField(reportService, "ratingServiceUrl", "http://localhost:8086");
        // Inject the mock RestTemplate into the service
        ReflectionTestUtils.setField(reportService, "restTemplate", restTemplate);
    }

    // --- generateMentorMonthlyReport ---

    @Test
    void generateMentorMonthlyReport_returnsByteArray() throws Exception {
        List<Map<String, Object>> sessions = List.of(
                Map.of("id", 1, "subject", "Java Basics",
                        "startTime", "2024-01-15T10:00:00",
                        "endTime", "2024-01-15T11:00:00",
                        "status", "COMPLETED"),
                Map.of("id", 2, "subject", "Spring Boot",
                        "startTime", "2024-01-20T14:00:00",
                        "endTime", "2024-01-20T15:00:00",
                        "status", "MISSED")
        );

        when(restTemplate.exchange(
                contains("/api/sessions/mentor/1"),
                eq(HttpMethod.GET), isNull(),
                any(ParameterizedTypeReference.class))
        ).thenReturn(ResponseEntity.ok(sessions));

        when(restTemplate.exchange(
                contains("/api/ratings/mentor/1/average"),
                eq(HttpMethod.GET), isNull(),
                any(ParameterizedTypeReference.class))
        ).thenReturn(ResponseEntity.ok(Map.of("averageRating", "4.2")));

        byte[] result = reportService.generateMentorMonthlyReport(1L, 1, 2024);

        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    void generateMentorMonthlyReport_noSessionsForMonth_returnsEmptyReport() throws Exception {
        // Sessions exist but none match the requested month
        List<Map<String, Object>> sessions = List.of(
                Map.of("id", 1, "subject", "Java",
                        "startTime", "2024-03-10T10:00:00",
                        "endTime", "2024-03-10T11:00:00",
                        "status", "COMPLETED")
        );

        when(restTemplate.exchange(
                contains("/api/sessions/mentor/2"),
                eq(HttpMethod.GET), isNull(),
                any(ParameterizedTypeReference.class))
        ).thenReturn(ResponseEntity.ok(sessions));

        when(restTemplate.exchange(
                contains("/api/ratings/mentor/2/average"),
                eq(HttpMethod.GET), isNull(),
                any(ParameterizedTypeReference.class))
        ).thenReturn(ResponseEntity.ok(Map.of("averageRating", "0.0")));

        // Request for January — no sessions should match
        byte[] result = reportService.generateMentorMonthlyReport(2L, 1, 2024);

        assertNotNull(result);
        assertTrue(result.length > 0); // Excel file still generated, just with 0 sessions
    }

    @Test
    void generateMentorMonthlyReport_ratingServiceFails_stillGeneratesReport() throws Exception {
        List<Map<String, Object>> sessions = List.of(
                Map.of("id", 1, "subject", "Java",
                        "startTime", "2024-01-10T10:00:00",
                        "endTime", "2024-01-10T11:00:00",
                        "status", "COMPLETED")
        );

        when(restTemplate.exchange(
                contains("/api/sessions/mentor/3"),
                eq(HttpMethod.GET), isNull(),
                any(ParameterizedTypeReference.class))
        ).thenReturn(ResponseEntity.ok(sessions));

        when(restTemplate.exchange(
                contains("/api/ratings/mentor/3/average"),
                eq(HttpMethod.GET), isNull(),
                any(ParameterizedTypeReference.class))
        ).thenThrow(new RuntimeException("Rating service down"));

        // Should not throw — rating failure is caught internally
        byte[] result = reportService.generateMentorMonthlyReport(3L, 1, 2024);

        assertNotNull(result);
        assertTrue(result.length > 0);
    }
}
