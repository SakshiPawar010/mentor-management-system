package com.mentormanagement.notificationservice;

import com.mentormanagement.notificationservice.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailService emailService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(emailService, "fromEmail", "noreply@mentorconnect.com");
    }

    // --- sendSessionCreatedToMentor ---

    @Test
    void sendSessionCreatedToMentor_sendsCorrectEmail() {
        emailService.sendSessionCreatedToMentor(
                "mentor@example.com", "John Mentor", "Java Basics", "2024-01-15 10:00", "http://meet.link");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("mentor@example.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("Java Basics"));
        assertTrue(msg.getText().contains("John Mentor"));
        assertTrue(msg.getText().contains("http://meet.link"));
    }

    // --- sendSessionBookedToStudent ---

    @Test
    void sendSessionBookedToStudent_sendsCorrectEmail() {
        emailService.sendSessionBookedToStudent(
                "student@example.com", "Jane Student", "John Mentor",
                "Java Basics", "2024-01-15 10:00", "http://meet.link");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("student@example.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("Java Basics"));
        assertTrue(msg.getText().contains("Jane Student"));
        assertTrue(msg.getText().contains("John Mentor"));
    }

    // --- sendSessionBookedToMentor ---

    @Test
    void sendSessionBookedToMentor_sendsCorrectEmail() {
        emailService.sendSessionBookedToMentor(
                "mentor@example.com", "John Mentor", "Jane Student", "Java Basics", "2024-01-15 10:00", 42L);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("mentor@example.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("42"));
        assertTrue(msg.getText().contains("Jane Student"));
    }

    // --- sendSessionConfirmedToStudent ---

    @Test
    void sendSessionConfirmedToStudent_sendsCorrectEmail() {
        emailService.sendSessionConfirmedToStudent(
                "student@example.com", "Jane Student", "John Mentor",
                "Java Basics", "2024-01-15 10:00", "http://meet.link");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("student@example.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("Confirmed"));
        assertTrue(msg.getText().contains("http://meet.link"));
    }

    // --- sendSessionCancelledToStudent ---

    @Test
    void sendSessionCancelledToStudent_sendsCorrectEmail() {
        emailService.sendSessionCancelledToStudent(
                "student@example.com", "Jane Student", "John Mentor", "Java Basics", "2024-01-15 10:00");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("student@example.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("Cancelled"));
        assertTrue(msg.getText().contains("cancelled"));
    }

    // --- sendSessionMissedToStudent ---

    @Test
    void sendSessionMissedToStudent_sendsCorrectEmail() {
        emailService.sendSessionMissedToStudent(
                "student@example.com", "Jane Student", "John Mentor", "Java Basics", "2024-01-15 10:00", 42L);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("student@example.com", msg.getTo()[0]);
        assertTrue(msg.getSubject().contains("Missed"));
        assertTrue(msg.getText().contains("42"));
    }

    // --- sendMissedSessionAlertToMentor ---

    @Test
    void sendMissedSessionAlertToMentor_sendsCorrectEmail() {
        emailService.sendMissedSessionAlertToMentor(
                "mentor@example.com", "John Mentor", "Jane Student", 42L, "Java Basics", "2024-01-15 10:00");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage msg = captor.getValue();
        assertEquals("mentor@example.com", msg.getTo()[0]);
        assertTrue(msg.getText().contains("MISSED"));
        assertTrue(msg.getText().contains("Jane Student"));
    }

    // --- fromEmail is set correctly ---

    @Test
    void emailService_fromEmailIsConfigured() {
        String fromEmail = (String) ReflectionTestUtils.getField(emailService, "fromEmail");
        assertNotNull(fromEmail);
        assertFalse(fromEmail.isEmpty());
    }
}
