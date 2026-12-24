package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.Subscription;

import java.util.List;

public interface SubscriptionService {

    Subscription buySubscription(String email, String plan);

    Subscription getActiveSubscription(String email);

    List<Subscription> getSubscriptionHistory(String email);

    void expireOverdueSubscriptions();

    void sendExpiryReminders();
}
