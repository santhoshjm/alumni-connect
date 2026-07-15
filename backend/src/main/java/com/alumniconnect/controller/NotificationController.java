package com.alumniconnect.controller;

import com.alumniconnect.entity.Notification;
import com.alumniconnect.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(@RequestParam Long userId, @RequestParam String role) {
        return ResponseEntity.ok(notificationService.getNotificationsForUser(userId, role));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@RequestParam Long userId, @RequestParam String role) {
        long count = notificationService.getUnreadCount(userId, role);
        return ResponseEntity.ok(Map.of("count", count));
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<Map<String, String>> markAllRead(@RequestParam Long userId, @RequestParam String role) {
        notificationService.markAllAsRead(userId, role);
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read."));
    }
}
