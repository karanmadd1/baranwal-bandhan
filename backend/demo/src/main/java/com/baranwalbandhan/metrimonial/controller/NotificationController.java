package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.entity.Notification;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import com.baranwalbandhan.metrimonial.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping
    public List<Notification> getMyNotifications(
            @RequestHeader("Authorization") String token
    ) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return notificationService.getMyNotifications(email);
    }

    @PutMapping("/{id}/read")
    public String markAsRead(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        return notificationService.markAsRead(id);
    }


}
