package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.entity.Notification;
import com.baranwalbandhan.metrimonial.repository.NotificationRepository;
import com.baranwalbandhan.metrimonial.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Override
    public void createNotification(String email, String message) {

        Notification notification = new Notification();
        notification.setRecipientEmail(email);
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now());

        // 🔥 ADD THIS
        notification.setType("GENERAL"); // default

        notificationRepository.save(notification);

        messagingTemplate.convertAndSend(
                "/topic/notifications/" + email,
                notification
        );
    }

    public void createNotification(String email, String message, String type) {

        Notification notification = new Notification();
        notification.setRecipientEmail(email);
        notification.setMessage(message);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setType(type);

        notificationRepository.save(notification);

        messagingTemplate.convertAndSend(
                "/topic/notifications/" + email,
                notification
        );
    }

    @Override
    public List<Notification> getMyNotifications(String email) {
        return notificationRepository.findByRecipientEmailOrderByCreatedAtDesc(email);
    }

    @Override
    public String markAsRead(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        notification.setRead(true);
        notificationRepository.save(notification);

        return "Marked as read";
    }
}