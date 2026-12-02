package com.mentormanagement.mentorservice;

import com.mentormanagement.mentorservice.entity.Mentor;
import com.mentormanagement.mentorservice.repository.MentorRepository;
import com.mentormanagement.mentorservice.service.MentorService;
import com.mentormanagement.mentorservice.client.UserServiceClient;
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
class MentorServiceTest {

    @Mock
    private MentorRepository mentorRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private MentorService mentorService;

    private Mentor sampleMentor;

    @BeforeEach
    void setUp() {
        sampleMentor = new Mentor(20L, "Java", "5 years");
        sampleMentor.setId(1L);
    }

    // --- createMentor ---

    @Test
    void createMentor_success() {
        when(mentorRepository.findByUserId(20L)).thenReturn(Optional.empty());
        when(mentorRepository.save(any(Mentor.class))).thenReturn(sampleMentor);

        Mentor result = mentorService.createMentor(20L, "Java", "5 years");

        assertNotNull(result);
        assertEquals(20L, result.getUserId());
        verify(mentorRepository).save(any(Mentor.class));
    }

    @Test
    void createMentor_alreadyExists_throwsException() {
        when(mentorRepository.findByUserId(20L)).thenReturn(Optional.of(sampleMentor));

        assertThrows(RuntimeException.class, () ->
                mentorService.createMentor(20L, "Java", "5 years"));

        verify(mentorRepository, never()).save(any());
    }

    // --- getAllMentors ---

    @Test
    void getAllMentors_returnsList() {
        when(mentorRepository.findAll()).thenReturn(List.of(sampleMentor));

        List<Mentor> result = mentorService.getAllMentors();

        assertEquals(1, result.size());
        assertEquals("Java", result.get(0).getExpertise());
    }

    // --- getMentorById ---

    @Test
    void getMentorById_found_returnsMentor() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(sampleMentor));

        Mentor result = mentorService.getMentorById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getMentorById_notFound_returnsNull() {
        when(mentorRepository.findById(99L)).thenReturn(Optional.empty());

        Mentor result = mentorService.getMentorById(99L);

        assertNull(result);
    }

    // --- getMentorByUserId ---

    @Test
    void getMentorByUserId_found_returnsMentor() {
        when(mentorRepository.findByUserId(20L)).thenReturn(Optional.of(sampleMentor));

        Mentor result = mentorService.getMentorByUserId(20L);

        assertNotNull(result);
        assertEquals(20L, result.getUserId());
    }

    // --- updateMentor ---

    @Test
    void updateMentor_updatesFields() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(sampleMentor));
        when(mentorRepository.save(any(Mentor.class))).thenAnswer(inv -> inv.getArgument(0));

        Mentor result = mentorService.updateMentor(1L, "Python", "7 years", "Expert in ML");

        assertEquals("Python", result.getExpertise());
        assertEquals("7 years", result.getExperience());
        assertEquals("Expert in ML", result.getBio());
    }

    @Test
    void updateMentor_notFound_throwsException() {
        when(mentorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                mentorService.updateMentor(99L, "Python", "7 years", "Bio"));
    }

    // --- registerMentor ---

    @Test
    void registerMentor_success() {
        when(userServiceClient.registerUser(any())).thenReturn(Map.of("success", true, "userId", 20));
        when(mentorRepository.save(any(Mentor.class))).thenReturn(sampleMentor);

        Mentor result = mentorService.registerMentor("mentor1", "Pass@123", "m@example.com",
                "Mentor One", "Java", "5 years");

        assertNotNull(result);
        verify(mentorRepository).save(any(Mentor.class));
    }

    @Test
    void registerMentor_userCreationFails_throwsException() {
        when(userServiceClient.registerUser(any())).thenReturn(Map.of("success", false));

        assertThrows(RuntimeException.class, () ->
                mentorService.registerMentor("mentor1", "Pass@123", "m@example.com",
                        "Mentor One", "Java", "5 years"));

        verify(mentorRepository, never()).save(any());
    }
}
