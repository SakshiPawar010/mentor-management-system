package com.mentormanagement.notificationservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    private void send(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    public void sendSessionCreatedToMentor(String mentorEmail, String mentorName,
                                            String subject, String startTime, String meetingLink) {
        send(mentorEmail, "Session Created: " + subject,
            "Dear " + mentorName + ",\n\nYou have successfully created a new session.\n\n" +
            "Details:\n  Subject : " + subject + "\n  Time    : " + startTime +
            "\n  Link    : " + meetingLink + "\n\nStudents can now book this session.\n\nMentor Management System");
    }

    public void sendSessionBookedToStudent(String toEmail, String studentName, String mentorName,
                                           String subject, String startTime, String meetingLink) {
        send(toEmail, "Session Booked: " + subject,
            "Dear " + studentName + ",\n\nYou have successfully booked a session.\n\n" +
            "Details:\n  Mentor  : " + mentorName + "\n  Subject : " + subject +
            "\n  Time    : " + startTime + "\n  Link    : " + meetingLink +
            "\n\nPlease join on time.\n\nMentor Management System");
    }

    public void sendSessionBookedToMentor(String mentorEmail, String mentorName,
                                          String studentName, String subject,
                                          String startTime, Long sessionId) {
        send(mentorEmail, "New Booking: " + subject + " - Session #" + sessionId,
            "Dear " + mentorName + ",\n\nA student has booked your session.\n\n" +
            "Details:\n  Session ID : " + sessionId + "\n  Student    : " + studentName +
            "\n  Subject    : " + subject + "\n  Time       : " + startTime +
            "\n\nPlease log in to confirm or cancel.\n\nMentor Management System");
    }

    public void sendSessionConfirmedToStudent(String studentEmail, String studentName,
                                              String mentorName, String subject,
                                              String startTime, String meetingLink) {
        send(studentEmail, "Session Confirmed: " + subject,
            "Dear " + studentName + ",\n\nYour mentor has confirmed your session.\n\n" +
            "Details:\n  Mentor  : " + mentorName + "\n  Subject : " + subject +
            "\n  Time    : " + startTime + "\n  Link    : " + meetingLink +
            "\n\nPlease join on time.\n\nMentor Management System");
    }

    public void sendSessionCancelledToStudent(String studentEmail, String studentName,
                                              String mentorName, String subject, String startTime) {
        send(studentEmail, "Session Cancelled: " + subject,
            "Dear " + studentName + ",\n\nYour session has been cancelled by the mentor.\n\n" +
            "Details:\n  Mentor  : " + mentorName + "\n  Subject : " + subject +
            "\n  Time    : " + startTime +
            "\n\nPlease browse other available sessions.\n\nMentor Management System");
    }

    public void sendSessionMissedToStudent(String studentEmail, String studentName,
                                           String mentorName, String subject,
                                           String startTime, Long sessionId) {
        send(studentEmail, "Missed Session - Session #" + sessionId,
            "Dear " + studentName + ",\n\nYou missed your scheduled session.\n\n" +
            "Details:\n  Session ID : " + sessionId + "\n  Mentor     : " + mentorName +
            "\n  Subject    : " + subject + "\n  Scheduled  : " + startTime +
            "\n\nPlease contact your mentor to reschedule.\n\nMentor Management System");
    }

    public void sendMissedSessionAlertToMentor(String mentorEmail, String mentorName,
                                               String studentName, Long sessionId,
                                               String subject, String startTime) {
        send(mentorEmail, "Student Did Not Join - Session #" + sessionId,
            "Dear " + mentorName + ",\n\nYour student did not join the scheduled session.\n\n" +
            "Details:\n  Session ID : " + sessionId + "\n  Student    : " + studentName +
            "\n  Subject    : " + subject + "\n  Scheduled  : " + startTime +
            "\n\nThe session has been marked as MISSED.\n\nMentor Management System");
    }
}
