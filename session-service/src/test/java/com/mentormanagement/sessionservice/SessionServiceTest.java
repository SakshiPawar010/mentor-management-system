package com.mentormanagement.sessionservice;

import com.mentormanagement.sessionservice.entity.Session;
import com.mentormanagement.sessionservice.entity.SessionBooking;
import com.mentormanagement.sessionservice.entity.SessionBooking.BookingStatus;
import com.mentormanagement.sessionservice.repository.SessionBookingRepository;
import com.mentormanagement.sessionservice.repository.SessionRepository;
import com.mentormanagement.sessionservice.service.SessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {

    @Mock
    private SessionRepository sessionRepository;

    @Mock
    private SessionBookingRepository bookingRepository;

    @InjectMocks
    private SessionService sessionService;

    private Session sampleSession;
    private SessionBooking sampleBooking;

    @BeforeEach
    void setUp() {
        sampleSession = new Session();
        sampleSession.setId(1L);
        sampleSession.setMentorId(5L);
        sampleSession.setSubject("Java Basics");
        sampleSession.setStartTime(LocalDateTime.now().plusDays(1));
        sampleSession.setStatus(Session.SessionStatus.OPEN);

        sampleBooking = new SessionBooking();
        sampleBooking.setId(1L);
        sampleBooking.setSessionId(1L);
        sampleBooking.setStudentId(10L);
        sampleBooking.setStatus(BookingStatus.PENDING);
    }

    // --- scheduleSession ---

    @Test
    void scheduleSession_setsOpenStatusAndSaves() {
        when(sessionRepository.save(any(Session.class))).thenReturn(sampleSession);

        Session result = sessionService.scheduleSession(sampleSession);

        assertEquals(Session.SessionStatus.OPEN, result.getStatus());
        verify(sessionRepository).save(sampleSession);
    }

    // --- getAllSessions ---

    @Test
    void getAllSessions_returnsList() {
        when(sessionRepository.findAll()).thenReturn(List.of(sampleSession));

        List<Session> result = sessionService.getAllSessions();

        assertEquals(1, result.size());
    }

    // --- getSessionById ---

    @Test
    void getSessionById_found_returnsSession() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(sampleSession));

        Session result = sessionService.getSessionById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void getSessionById_notFound_throwsException() {
        when(sessionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> sessionService.getSessionById(99L));
    }

    // --- getSessionsByMentor ---

    @Test
    void getSessionsByMentor_returnsMentorSessions() {
        when(sessionRepository.findByMentorId(5L)).thenReturn(List.of(sampleSession));

        List<Session> result = sessionService.getSessionsByMentor(5L);

        assertEquals(1, result.size());
        assertEquals(5L, result.get(0).getMentorId());
    }

    // --- updateSessionStatus ---

    @Test
    void updateSessionStatus_updatesAndSaves() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(sampleSession));
        when(sessionRepository.save(any(Session.class))).thenAnswer(inv -> inv.getArgument(0));

        Session result = sessionService.updateSessionStatus(1L, Session.SessionStatus.COMPLETED);

        assertEquals(Session.SessionStatus.COMPLETED, result.getStatus());
    }

    // --- bookSession ---

    @Test
    void bookSession_openSession_createsBooking() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(sampleSession));
        when(bookingRepository.existsBySessionIdAndStudentId(1L, 10L)).thenReturn(false);
        when(bookingRepository.save(any(SessionBooking.class))).thenReturn(sampleBooking);

        SessionBooking result = sessionService.bookSession(1L, 10L);

        assertNotNull(result);
        assertEquals(BookingStatus.PENDING, result.getStatus());
    }

    @Test
    void bookSession_closedSession_throwsException() {
        sampleSession.setStatus(Session.SessionStatus.CLOSED);
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(sampleSession));

        assertThrows(RuntimeException.class, () -> sessionService.bookSession(1L, 10L));

        verify(bookingRepository, never()).save(any());
    }

    @Test
    void bookSession_alreadyBooked_throwsException() {
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(sampleSession));
        when(bookingRepository.existsBySessionIdAndStudentId(1L, 10L)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> sessionService.bookSession(1L, 10L));

        verify(bookingRepository, never()).save(any());
    }

    // --- getBookingsByStudent ---

    @Test
    void getBookingsByStudent_returnsBookings() {
        when(bookingRepository.findByStudentId(10L)).thenReturn(List.of(sampleBooking));

        List<SessionBooking> result = sessionService.getBookingsByStudent(10L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getStudentId());
    }

    // --- getBookingsBySession ---

    @Test
    void getBookingsBySession_returnsBookings() {
        when(bookingRepository.findBySessionId(1L)).thenReturn(List.of(sampleBooking));

        List<SessionBooking> result = sessionService.getBookingsBySession(1L);

        assertEquals(1, result.size());
    }

    // --- updateBookingStatus ---

    @Test
    void updateBookingStatus_confirmsBooking() {
        when(bookingRepository.findBySessionIdAndStudentId(1L, 10L)).thenReturn(Optional.of(sampleBooking));
        when(bookingRepository.save(any(SessionBooking.class))).thenAnswer(inv -> inv.getArgument(0));
        // stub getSessionById for notification path (called inside notifyBookingStatusChange)
        when(sessionRepository.findById(1L)).thenReturn(Optional.of(sampleSession));

        SessionBooking result = sessionService.updateBookingStatus(1L, 10L, BookingStatus.CONFIRMED);

        assertEquals(BookingStatus.CONFIRMED, result.getStatus());
    }

    @Test
    void updateBookingStatus_bookingNotFound_throwsException() {
        when(bookingRepository.findBySessionIdAndStudentId(99L, 10L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                sessionService.updateBookingStatus(99L, 10L, BookingStatus.CONFIRMED));
    }
}
