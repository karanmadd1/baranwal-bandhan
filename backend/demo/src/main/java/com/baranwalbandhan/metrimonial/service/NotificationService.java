package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.Notification;

import java.util.List;

public interface NotificationService {

    void createNotification(String email, String message);

    void createNotification(String email, String message, String type);

    List<Notification> getMyNotifications(String email);

    String markAsRead(Long id);


}
