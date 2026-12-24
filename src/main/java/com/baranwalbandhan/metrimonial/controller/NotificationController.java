package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.entity.Notification;
import com.baranwalbandhan.metrimonial.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {

        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(Authentication authentication) {

        String email = authentication.getName();

        List<Notification> notifications = notificationService.getNotifications(email);

        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<String> markAsRead(@PathVariable Long id, Authentication authentication) {

        String email = authentication.getName();

        notificationService.markAsRead(id, email);

        return ResponseEntity.ok("Marked as read");
    }
}