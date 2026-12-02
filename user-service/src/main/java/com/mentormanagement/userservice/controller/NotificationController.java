package com.mentormanagement.userservice.controller;

import com.mentormanagement.userservice.entity.Notification;
import com.mentormanagement.userservice.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationRepository repo;

    // Get all notifications for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotifications(@PathVariable Long userId) {
        List<Notification> notifications = repo.findByUserIdOrderByCreatedAtDesc(userId);
        long unread = repo.countByUserIdAndReadFalse(userId);
        return ResponseEntity.ok(Map.of("notifications", notifications, "unreadCount", unread));
    }

    // Create a notification (called by other services)
    @PostMapping
    public ResponseEntity<?> createNotification(@RequestBody Map<String, Object> request) {
        try {
            Notification n = new Notification();
            n.setUserId(Long.valueOf(request.get("userId").toString()));
            n.setTitle(request.get("title").toString());
            n.setMessage(request.get("message").toString());
            if (request.containsKey("type")) n.setType(request.get("type").toString());
            repo.save(n);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    // Mark all notifications as read for a user
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<?> markAllRead(@PathVariable Long userId) {
        repo.markAllReadByUserId(userId);
        return ResponseEntity.ok(Map.of("success", true));
    }

    // Mark single notification as read
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable Long id) {
        repo.findById(id).ifPresent(n -> { n.setRead(true); repo.save(n); });
        return ResponseEntity.ok(Map.of("success", true));
    }
}
