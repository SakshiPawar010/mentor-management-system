package com.mentormanagement.mentorservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "mentors")
public class Mentor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private Long userId;
    
    private String expertise;
    private String experience;
    
    @Column(columnDefinition = "TEXT")
    private String bio;
    
    public Mentor() {}
    
    public Mentor(Long userId, String expertise, String experience) {
        this.userId = userId;
        this.expertise = expertise;
        this.experience = experience;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getExpertise() { return expertise; }
    public void setExpertise(String expertise) { this.expertise = expertise; }
    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }
}