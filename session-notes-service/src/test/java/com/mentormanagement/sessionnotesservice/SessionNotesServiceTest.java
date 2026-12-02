package com.mentormanagement.sessionnotesservice;

import com.mentormanagement.sessionnotesservice.client.SessionServiceClient;
import com.mentormanagement.sessionnotesservice.entity.SessionNotes;
import com.mentormanagement.sessionnotesservice.repository.SessionNotesRepository;
import com.mentormanagement.sessionnotesservice.service.SessionNotesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionNotesServiceTest {

    @Mock
    private SessionNotesRepository sessionNotesRepository;

    @Mock
    private SessionServiceClient sessionServiceClient;

    @InjectMocks
    private SessionNotesService sessionNotesService;

    private SessionNotes sampleNotes;

    @BeforeEach
    void setUp() {
        sampleNotes = new SessionNotes(1L, "Java OOP", "Practice more", "Good progress");
        sampleNotes.setId(1L);
    }

    // --- addSessionNotes ---

    @Test
    void addSessionNotes_success() {
        when(sessionServiceClient.getSessionById(1L)).thenReturn(Map.of("id", 1));
        when(sessionNotesRepository.findBySessionId(1L)).thenReturn(Optional.empty());
        when(sessionNotesRepository.save(any(SessionNotes.class))).thenReturn(sampleNotes);

        SessionNotes result = sessionNotesService.addSessionNotes(1L, "Java OOP", "Practice more", "Good progress");

        assertNotNull(result);
        assertEquals("Java OOP", result.getTopicsCovered());
        verify(sessionNotesRepository).save(any(SessionNotes.class));
    }

    @Test
    void addSessionNotes_sessionNotFound_throwsException() {
        when(sessionServiceClient.getSessionById(99L)).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () ->
                sessionNotesService.addSessionNotes(99L, "Java", "Practice", "Notes"));

        verify(sessionNotesRepository, never()).save(any());
    }

    @Test
    void addSessionNotes_alreadyExists_throwsException() {
        when(sessionServiceClient.getSessionById(1L)).thenReturn(Map.of("id", 1));
        when(sessionNotesRepository.findBySessionId(1L)).thenReturn(Optional.of(sampleNotes));

        assertThrows(RuntimeException.class, () ->
                sessionNotesService.addSessionNotes(1L, "Java OOP", "Practice", "Notes"));

        verify(sessionNotesRepository, never()).save(any());
    }

    // --- getSessionNotes ---

    @Test
    void getSessionNotes_found_returnsNotes() {
        when(sessionNotesRepository.findBySessionId(1L)).thenReturn(Optional.of(sampleNotes));

        SessionNotes result = sessionNotesService.getSessionNotes(1L);

        assertNotNull(result);
        assertEquals(1L, result.getSessionId());
    }

    @Test
    void getSessionNotes_notFound_returnsNull() {
        when(sessionNotesRepository.findBySessionId(99L)).thenReturn(Optional.empty());

        SessionNotes result = sessionNotesService.getSessionNotes(99L);

        assertNull(result);
    }

    // --- updateSessionNotes ---

    @Test
    void updateSessionNotes_success() {
        when(sessionNotesRepository.findBySessionId(1L)).thenReturn(Optional.of(sampleNotes));
        when(sessionNotesRepository.save(any(SessionNotes.class))).thenAnswer(inv -> inv.getArgument(0));

        SessionNotes result = sessionNotesService.updateSessionNotes(1L, "Spring Boot", "Read docs", "Updated");

        assertEquals("Spring Boot", result.getTopicsCovered());
        assertEquals("Read docs", result.getSuggestions());
        assertEquals("Updated", result.getAdditionalNotes());
    }

    @Test
    void updateSessionNotes_notFound_throwsException() {
        when(sessionNotesRepository.findBySessionId(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                sessionNotesService.updateSessionNotes(99L, "Topic", "Suggestion", "Notes"));
    }

    // --- generateInterviewQuestions ---

    @Test
    void generateInterviewQuestions_knownTopic_returnsQuestions() {
        List<Map<String, String>> questions = sessionNotesService.generateInterviewQuestions("Java, Spring");

        assertFalse(questions.isEmpty());
        assertTrue(questions.stream().anyMatch(q -> q.containsKey("question")));
        assertTrue(questions.stream().anyMatch(q -> q.containsKey("difficulty")));
    }

    @Test
    void generateInterviewQuestions_unknownTopic_returnsFallbackQuestions() {
        List<Map<String, String>> questions = sessionNotesService.generateInterviewQuestions("Quantum Computing");

        assertFalse(questions.isEmpty());
        assertTrue(questions.get(0).get("question").contains("Quantum Computing"));
    }

    @Test
    void generateInterviewQuestions_multipleTopic_returnsQuestionsForEach() {
        List<Map<String, String>> questions = sessionNotesService.generateInterviewQuestions("java, docker");

        // Should contain questions from both java and docker banks
        assertTrue(questions.size() > 4);
    }
}
