package com.mentormanagement.studentservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;

@Service
public class InterviewPrepService {

    @Value("${aws.access.key.id}")
    private String accessKeyId;

    @Value("${aws.secret.access.key}")
    private String secretAccessKey;

    @Value("${aws.region}")
    private String region;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public String askQuestion(String topic, String question) {
        String prompt = "You are an expert technical interviewer. " +
                "Topic: " + topic + ". " +
                "Question: " + question + ". " +
                "Give a clear, concise answer suitable for a student preparing for interviews.";

        try {
            BedrockRuntimeClient client = BedrockRuntimeClient.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
                .build();

            Map<String, Object> requestBody = Map.of(
                "anthropic_version", "bedrock-2023-05-31",
                "max_tokens", 1024,
                "messages", List.of(Map.of("role", "user", "content", prompt))
            );

            String requestJson = objectMapper.writeValueAsString(requestBody);

            InvokeModelResponse response = client.invokeModel(InvokeModelRequest.builder()
                .modelId("anthropic.claude-3-haiku-20240307-v1:0")
                .contentType("application/json")
                .accept("application/json")
                .body(SdkBytes.fromUtf8String(requestJson))
                .build());

            Map<?, ?> responseMap = objectMapper.readValue(response.body().asUtf8String(), Map.class);
            List<?> content = (List<?>) responseMap.get("content");
            Map<?, ?> first = (Map<?, ?>) content.get(0);
            return first.get("text").toString();

        } catch (Exception e) {
            return getFallbackAnswer(topic, question);
        }
    }

    private String getFallbackAnswer(String topic, String question) {
        String q = question.toLowerCase();
        String t = topic.toLowerCase();

        if (q.contains("what is") || q.contains("define") || q.contains("explain")) {
            if (t.contains("java") || q.contains("java")) {
                if (q.contains("oops") || q.contains("oop")) return "OOP (Object-Oriented Programming) in Java is based on 4 pillars:\n1. Encapsulation - bundling data and methods together\n2. Inheritance - child class inherits from parent\n3. Polymorphism - one interface, many implementations\n4. Abstraction - hiding implementation details";
                if (q.contains("jvm")) return "JVM (Java Virtual Machine) is the runtime engine that executes Java bytecode. It provides platform independence — write once, run anywhere.";
                if (q.contains("interface")) return "An interface in Java is a contract that defines abstract methods. A class implements an interface and must provide implementations for all its methods. Since Java 8, interfaces can have default and static methods.";
                if (q.contains("thread") || q.contains("multithreading")) return "Multithreading in Java allows concurrent execution of two or more threads. Key classes: Thread, Runnable, ExecutorService. Important concepts: synchronization, deadlock, volatile keyword.";
                if (q.contains("collection")) return "Java Collections Framework includes: List (ArrayList, LinkedList), Set (HashSet, TreeSet), Map (HashMap, TreeMap), Queue (PriorityQueue). Use List for ordered duplicates, Set for unique elements, Map for key-value pairs.";
                return "Java is a high-level, object-oriented, platform-independent programming language. It follows WORA (Write Once Run Anywhere) principle using JVM. Key features: strong typing, garbage collection, rich standard library.";
            }
            if (q.contains("python")) return "Python is a high-level, interpreted, dynamically-typed programming language known for its simplicity and readability. It supports multiple paradigms: OOP, functional, procedural. Widely used in data science, web development, and automation.";
            if (q.contains("array") || q.contains("arraylist")) return "Array: fixed-size, stores same type elements, O(1) access by index.\nArrayList: dynamic size, part of Java Collections, allows resizing automatically. Use Array for performance-critical fixed-size data, ArrayList for dynamic data.";
            if (q.contains("linked list")) return "A LinkedList is a linear data structure where each element (node) contains data and a pointer to the next node. Advantages: O(1) insertion/deletion at head. Disadvantages: O(n) access by index, extra memory for pointers.";
            if (q.contains("stack")) return "A Stack is a LIFO (Last In First Out) data structure. Operations: push (add), pop (remove), peek (view top). Used in: function call stack, undo operations, expression evaluation.";
            if (q.contains("queue")) return "A Queue is a FIFO (First In First Out) data structure. Operations: enqueue (add), dequeue (remove). Used in: task scheduling, BFS traversal, print spooling.";
            if (q.contains("sql") || q.contains("database")) return "SQL (Structured Query Language) is used to manage relational databases. Key commands: SELECT, INSERT, UPDATE, DELETE (DML); CREATE, ALTER, DROP (DDL). Important concepts: joins, indexes, transactions, normalization.";
        }

        if (q.contains("difference") || q.contains("vs") || q.contains("compare")) {
            if (q.contains("abstract") && q.contains("interface")) return "Abstract Class vs Interface:\n- Abstract class can have state (fields), Interface cannot (before Java 8)\n- A class can implement multiple interfaces but extend only one abstract class\n- Use abstract class for shared base behavior, interface for defining contracts";
            if (q.contains("arraylist") && q.contains("linkedlist")) return "ArrayList vs LinkedList:\n- ArrayList: O(1) random access, O(n) insert/delete in middle\n- LinkedList: O(n) random access, O(1) insert/delete at ends\n- Use ArrayList for frequent reads, LinkedList for frequent insertions";
            if (q.contains("hashmap") && q.contains("hashtable")) return "HashMap vs Hashtable:\n- HashMap: not synchronized, allows null key/value, faster\n- Hashtable: synchronized, no null keys/values, thread-safe but slower\n- Prefer HashMap + ConcurrentHashMap for thread safety in modern Java";
        }

        return "Great question about " + topic + "!\n\nFor interview preparation on this topic, focus on:\n" +
               "1. Core concepts and definitions\n" +
               "2. Real-world use cases and examples\n" +
               "3. Common pitfalls and best practices\n" +
               "4. Time/space complexity (for DS/Algo questions)\n" +
               "5. Comparison with alternatives\n\n" +
               "Tip: Always explain your thought process clearly during interviews.";
    }
}
