package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.dto.response.OrderResponse;
import com.baranwalbandhan.metrimonial.service.PaymentService;
import com.baranwalbandhan.metrimonial.service.SubscriptionService;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private SubscriptionService subscriptionService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/create-order")
    public OrderResponse createOrder(@RequestParam int amount) {
        return paymentService.createOrder(amount);
    }

    @PostMapping("/verify")
    public String verifyPayment(
            @RequestParam String orderId,
            @RequestParam String paymentId,
            @RequestParam String signature,
            @RequestParam String plan,
            @RequestHeader("Authorization") String token
    ) {

        String email = jwtUtil.extractEmail(token.substring(7));

        // 1. Verify payment
        paymentService.verifyPayment(orderId, paymentId, signature);

        // 2. Activate subscription
        return subscriptionService.buySubscription(email, plan);
    }
}