package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.entity.Subscription;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import com.baranwalbandhan.metrimonial.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/subscription")
public class SubscriptionController {

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/buy")
    public String buySubscription(
            @RequestParam String plan,
            @RequestHeader("Authorization") String token
    ) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return subscriptionService.buySubscription(email, plan);
    }

    @GetMapping("/me")
    public Subscription getMySubscription(
            @RequestHeader("Authorization") String token
    ) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return subscriptionService.getMySubscription(email);
    }
}
