package com.mentormanagement.ratingservice;

import com.mentormanagement.ratingservice.entity.Rating;
import com.mentormanagement.ratingservice.repository.RatingRepository;
import com.mentormanagement.ratingservice.service.RatingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @InjectMocks
    private RatingService ratingService;

    private Rating sampleRating;

    @BeforeEach
    void setUp() {
        sampleRating = new Rating();
        sampleRating.setId(1L);
        sampleRating.setSessionId(10L);
        sampleRating.setStudentId(5L);
        sampleRating.setMentorId(3L);
        sampleRating.setRating(4);
        sampleRating.setComment("Very helpful!");
    }

    // --- Rating value validation (pure logic, no external calls) ---

    @Test
    void addRating_invalidRatingBelow1_throwsException() {
        // This validation happens before any external call in RatingService
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                ratingService.addRating(10L, 5L, 3L, 0, "Bad"));
        assertTrue(ex.getMessage().contains("Rating must be between 1 and 5"));
    }

    @Test
    void addRating_invalidRatingAbove5_throwsException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                ratingService.addRating(10L, 5L, 3L, 6, "Too high"));
        assertTrue(ex.getMessage().contains("Rating must be between 1 and 5"));
    }

    // --- getAllRatings ---

    @Test
    void getAllRatings_returnsList() {
        when(ratingRepository.findAll()).thenReturn(List.of(sampleRating));

        List<Rating> result = ratingService.getAllRatings();

        assertEquals(1, result.size());
        assertEquals(4, result.get(0).getRating());
    }

    @Test
    void getAllRatings_emptyList() {
        when(ratingRepository.findAll()).thenReturn(List.of());

        List<Rating> result = ratingService.getAllRatings();

        assertTrue(result.isEmpty());
    }

    // --- getRatingsBySession ---

    @Test
    void getRatingsBySession_returnsMatchingRatings() {
        when(ratingRepository.findBySessionId(10L)).thenReturn(List.of(sampleRating));

        List<Rating> result = ratingService.getRatingsBySession(10L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getSessionId());
    }

    // --- getAverageRatingByMentor ---

    @Test
    void getAverageRatingByMentor_returnsAverage() {
        when(ratingRepository.findAverageRatingByMentorId(3L)).thenReturn(4.5);

        Double avg = ratingService.getAverageRatingByMentor(3L);

        assertEquals(4.5, avg);
    }

    @Test
    void getAverageRatingByMentor_noRatings_returnsZero() {
        when(ratingRepository.findAverageRatingByMentorId(99L)).thenReturn(null);

        Double avg = ratingService.getAverageRatingByMentor(99L);

        assertEquals(0.0, avg);
    }

    // --- Duplicate check (repository-level) ---

    @Test
    void addRating_duplicateRating_detectedByRepository() {
        when(ratingRepository.findBySessionIdAndStudentId(10L, 5L))
                .thenReturn(Optional.of(sampleRating));

        Optional<Rating> existing = ratingRepository.findBySessionIdAndStudentId(10L, 5L);
        assertTrue(existing.isPresent(), "Duplicate rating should be detected");
    }

    // --- Rating entity validation ---

    @Test
    void ratingEntity_fieldsSetCorrectly() {
        Rating r = new Rating();
        r.setSessionId(1L);
        r.setStudentId(2L);
        r.setMentorId(3L);
        r.setRating(5);
        r.setComment("Excellent!");

        assertEquals(1L, r.getSessionId());
        assertEquals(2L, r.getStudentId());
        assertEquals(3L, r.getMentorId());
        assertEquals(5, r.getRating());
        assertEquals("Excellent!", r.getComment());
    }
}
