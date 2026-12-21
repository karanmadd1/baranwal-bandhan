package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.entity.Subscription;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.SubscriptionRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public String buySubscription(String email, String plan) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endDate;

        if (plan.equalsIgnoreCase("MONTHLY")) {
            endDate = now.plusMonths(1);
        } else {
            endDate = now.plusYears(1);
        }

        Subscription subscription = new Subscription();
        subscription.setEmail(email);
        subscription.setStartDate(now);
        subscription.setEndDate(endDate);
        subscription.setPlan(plan);
        subscription.setActive(true);

        subscriptionRepository.save(subscription);

        // 🔥 Update user premium
        user.setPremium(true);
        userRepository.save(user);

        return "Subscription activated";
    }

    @Override
    public boolean isPremium(String email) {

        Optional<Subscription> sub =
                subscriptionRepository.findByEmailAndActiveTrue(email);

        if (sub.isEmpty()) return false;

        if (sub.get().getEndDate().isBefore(LocalDateTime.now())) {
            return false;
        }

        return true;
    }

    @Override
    public Subscription getMySubscription(String email) {
        return subscriptionRepository.findByEmailAndActiveTrue(email)
                .orElseThrow(() -> new RuntimeException("No active subscription"));
    }
}