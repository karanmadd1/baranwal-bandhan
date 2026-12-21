package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.Subscription;

public interface SubscriptionService {

    String buySubscription(String email, String plan);

    boolean isPremium(String email);

    Subscription getMySubscription(String email);
}
