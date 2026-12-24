package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.Notification;

import java.util.List;

public interface NotificationService {

    List<Notification> getNotifications(String email);

    void markAsRead(Long id, String email);

    Notification createNotification(String recipientEmail, String message, String type);
}
