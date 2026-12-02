package com.mentormanagement.sessionnotesservice.service;

import com.mentormanagement.sessionnotesservice.client.SessionServiceClient;
import com.mentormanagement.sessionnotesservice.entity.SessionNotes;
import com.mentormanagement.sessionnotesservice.repository.SessionNotesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class SessionNotesService {

    @Autowired private SessionNotesRepository sessionNotesRepository;
    @Autowired private SessionServiceClient sessionServiceClient;

    public SessionNotes addSessionNotes(Long sessionId, String topicsCovered, String suggestions, String additionalNotes) {
        // Validate session exists
        try {
            sessionServiceClient.getSessionById(sessionId);
        } catch (Exception e) {
            throw new RuntimeException("Session not found with ID: " + sessionId);
        }

        // Reject if notes already exist
        if (sessionNotesRepository.findBySessionId(sessionId).isPresent()) {
            throw new RuntimeException("Notes already exist for session ID: " + sessionId + ". Use update instead.");
        }

        SessionNotes notes = new SessionNotes(sessionId, topicsCovered, suggestions, additionalNotes);
        return sessionNotesRepository.save(notes);
    }

    public SessionNotes getSessionNotes(Long sessionId) {
        return sessionNotesRepository.findBySessionId(sessionId).orElse(null);
    }

    public SessionNotes updateSessionNotes(Long sessionId, String topicsCovered, String suggestions, String additionalNotes) {
        SessionNotes notes = sessionNotesRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new RuntimeException("Session notes not found"));
        notes.setTopicsCovered(topicsCovered);
        notes.setSuggestions(suggestions);
        notes.setAdditionalNotes(additionalNotes);
        return sessionNotesRepository.save(notes);
    }

    public List<Map<String, String>> generateInterviewQuestions(String topicsCovered) {
        List<Map<String, String>> questions = new ArrayList<>();
        List<String> topics = Arrays.asList(topicsCovered.split(",|\n"));

        Map<String, List<Map<String, String>>> questionBank = new HashMap<>();
        questionBank.put("java", Arrays.asList(
            Map.of("question", "What is the difference between JDK, JRE, and JVM?", "difficulty", "Easy"),
            Map.of("question", "Explain OOP concepts: Inheritance, Polymorphism, Encapsulation, Abstraction.", "difficulty", "Medium"),
            Map.of("question", "What is the difference between ArrayList and LinkedList?", "difficulty", "Medium"),
            Map.of("question", "Explain the concept of multithreading in Java.", "difficulty", "Hard"),
            Map.of("question", "What is the difference between checked and unchecked exceptions?", "difficulty", "Medium")
        ));
        questionBank.put("spring", Arrays.asList(
            Map.of("question", "What is Dependency Injection and how does Spring implement it?", "difficulty", "Medium"),
            Map.of("question", "Explain the difference between @Component, @Service, @Repository, and @Controller.", "difficulty", "Medium"),
            Map.of("question", "What is Spring Boot Auto-Configuration?", "difficulty", "Medium"),
            Map.of("question", "How does Spring Security work?", "difficulty", "Hard"),
            Map.of("question", "What is the difference between @RestController and @Controller?", "difficulty", "Easy")
        ));
        questionBank.put("microservices", Arrays.asList(
            Map.of("question", "What are microservices and how do they differ from monolithic architecture?", "difficulty", "Medium"),
            Map.of("question", "What is Service Discovery and how does Eureka work?", "difficulty", "Medium"),
            Map.of("question", "Explain the role of API Gateway in microservices.", "difficulty", "Medium"),
            Map.of("question", "What is the Circuit Breaker pattern?", "difficulty", "Hard"),
            Map.of("question", "How do microservices communicate with each other?", "difficulty", "Medium")
        ));
        questionBank.put("database", Arrays.asList(
            Map.of("question", "What is the difference between SQL and NoSQL databases?", "difficulty", "Easy"),
            Map.of("question", "Explain database normalization and its forms.", "difficulty", "Medium"),
            Map.of("question", "What are ACID properties in database transactions?", "difficulty", "Medium"),
            Map.of("question", "What is indexing and how does it improve query performance?", "difficulty", "Medium"),
            Map.of("question", "Explain the difference between INNER JOIN, LEFT JOIN, and RIGHT JOIN.", "difficulty", "Easy")
        ));
        questionBank.put("rest", Arrays.asList(
            Map.of("question", "What are REST principles and HTTP methods?", "difficulty", "Easy"),
            Map.of("question", "What is the difference between PUT and PATCH?", "difficulty", "Easy"),
            Map.of("question", "How do you handle authentication in REST APIs?", "difficulty", "Medium"),
            Map.of("question", "What is JWT and how does it work?", "difficulty", "Medium"),
            Map.of("question", "What are HTTP status codes and their meanings?", "difficulty", "Easy")
        ));
        questionBank.put("docker", Arrays.asList(
            Map.of("question", "What is Docker and how does it differ from a virtual machine?", "difficulty", "Easy"),
            Map.of("question", "Explain Dockerfile and docker-compose.", "difficulty", "Medium"),
            Map.of("question", "What is a Docker container vs Docker image?", "difficulty", "Easy"),
            Map.of("question", "How do you manage environment variables in Docker?", "difficulty", "Medium")
        ));

        for (String topic : topics) {
            String t = topic.trim().toLowerCase();
            for (Map.Entry<String, List<Map<String, String>>> entry : questionBank.entrySet()) {
                if (t.contains(entry.getKey())) {
                    questions.addAll(entry.getValue());
                    break;
                }
            }
        }

        if (questions.isEmpty()) {
            questions.add(Map.of("question", "Explain the key concepts covered in your session: " + topicsCovered, "difficulty", "Medium"));
            questions.add(Map.of("question", "What are the best practices for " + topicsCovered + "?", "difficulty", "Medium"));
            questions.add(Map.of("question", "What are common challenges when working with " + topicsCovered + "?", "difficulty", "Hard"));
        }
        return questions;
    }
}
