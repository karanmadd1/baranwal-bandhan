package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.entity.Subscription;
import com.baranwalbandhan.metrimonial.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/subscription")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/buy")
    public ResponseEntity<Subscription> buySubscription(
            Authentication authentication,
            @RequestParam String plan
    ) {
        Subscription subscription = subscriptionService.buySubscription(authentication.getName(), plan);
        return ResponseEntity.ok(subscription);
    }

    @GetMapping("/me")
    public ResponseEntity<Subscription> getMySubscription(Authentication authentication) {
        return ResponseEntity.ok(subscriptionService.getActiveSubscription(authentication.getName()));
    }

    @GetMapping("/history")
    public ResponseEntity<List<Subscription>> getMySubscriptionHistory(Authentication authentication) {
        return ResponseEntity.ok(subscriptionService.getSubscriptionHistory(authentication.getName()));
    }
}
