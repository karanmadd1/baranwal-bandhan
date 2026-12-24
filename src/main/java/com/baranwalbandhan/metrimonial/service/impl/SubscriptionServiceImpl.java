package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.entity.Subscription;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.exception.CustomException;
import com.baranwalbandhan.metrimonial.repository.SubscriptionRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.NotificationService;
import com.baranwalbandhan.metrimonial.service.SubscriptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private static final String ADMIN_EMAIL = "admin@gmail.com";

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public SubscriptionServiceImpl(
            SubscriptionRepository subscriptionRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public Subscription buySubscription(String email, String plan) {
        String normalizedPlan = normalizePlan(plan);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException("User not found"));

        LocalDateTime now = LocalDateTime.now();

        // Deactivate any existing active subscription so there is a single active record
        subscriptionRepository.findFirstByEmailAndActiveTrueOrderByEndDateDesc(email)
                .ifPresent(existing -> {
                    existing.setActive(false);
                    subscriptionRepository.save(existing);
                });

        LocalDateTime endDate = switch (normalizedPlan) {
            case "MONTHLY" -> now.plusMonths(1);
            case "YEARLY" -> now.plusYears(1);
            default -> throw new CustomException("Invalid subscription plan: " + plan);
        };

        Subscription subscription = new Subscription();
        subscription.setEmail(email);
        subscription.setPlan(normalizedPlan);
        subscription.setStartDate(now);
        subscription.setEndDate(endDate);
        subscription.setActive(true);

        Subscription saved = subscriptionRepository.save(subscription);

        user.setPremium(true);
        userRepository.save(user);

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Subscription getActiveSubscription(String email) {
        return subscriptionRepository.findFirstByEmailAndActiveTrueOrderByEndDateDesc(email)
                .orElseThrow(() -> new CustomException("No active subscription"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Subscription> getSubscriptionHistory(String email) {
        return subscriptionRepository.findByEmailOrderByStartDateDesc(email);
    }

    @Override
    @Transactional
    public void expireOverdueSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        List<Subscription> expiredSubscriptions = subscriptionRepository.findByActiveTrueAndEndDateBefore(now);

        for (Subscription sub : expiredSubscriptions) {
            sub.setActive(false);
            subscriptionRepository.save(sub);

            userRepository.findByEmail(sub.getEmail()).ifPresent(user -> {
                user.setPremium(false);
                userRepository.save(user);
            });

            notificationService.createNotification(sub.getEmail(), "Your subscription has expired.", "GENERAL");
            notificationService.createNotification(ADMIN_EMAIL, "Subscription expired for user: " + sub.getEmail(), "GENERAL");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public void sendExpiryReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusHours(24);

        List<Subscription> expiringSoon = subscriptionRepository.findByActiveTrueAndEndDateBetween(now, tomorrow);

        for (Subscription sub : expiringSoon) {
            notificationService.createNotification(
                    sub.getEmail(),
                    "Your subscription will expire tomorrow. Please renew.",
                    "SUBSCRIPTION_REMINDER"
            );
        }
    }

    private String normalizePlan(String plan) {
        if (plan == null || plan.isBlank()) {
            throw new CustomException("Subscription plan is required");
        }
        return plan.trim().toUpperCase(Locale.ROOT);
    }
}
