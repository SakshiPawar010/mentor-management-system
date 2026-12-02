package com.mentormanagement.studentservice.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    @JsonProperty("id")
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    @JsonProperty("userId")
    private Long userId;
    
    @Column(name = "course")
    @JsonProperty("course")
    private String course;
    
    @Column(name = "year")
    @JsonProperty("year")
    private String year;
    
    public Student() {}
    
    public Student(Long userId, String course, String year) {
        this.userId = userId;
        this.course = course;
        this.year = year;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }
    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }
}