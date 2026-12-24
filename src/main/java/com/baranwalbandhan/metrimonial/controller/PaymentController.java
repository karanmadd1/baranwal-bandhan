package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.entity.PaymentOrder;
import com.baranwalbandhan.metrimonial.entity.Subscription;
import com.baranwalbandhan.metrimonial.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-order")
    public ResponseEntity createOrder(
            Authentication authentication,
            @RequestParam int amount,
            @RequestParam(defaultValue = "MONTHLY") String plan
    ) {
        return ResponseEntity.ok(paymentService.createOrder(authentication.getName(), amount, plan));
    }

    @PostMapping("/verify")
    public ResponseEntity<Subscription> verifyPayment(
            Authentication authentication,
            @RequestParam String orderId,
            @RequestParam String paymentId,
            @RequestParam String signature,
            @RequestParam(required = false) String plan
    ) {
        Subscription subscription = paymentService.verifyAndActivateSubscription(
                authentication.getName(), orderId, paymentId, signature, plan
        );
        return ResponseEntity.ok(subscription);
    }

    @GetMapping("/history")
    public ResponseEntity<List<PaymentOrder>> getHistory(Authentication authentication) {
        return ResponseEntity.ok(paymentService.getPaymentHistory(authentication.getName()));
    }

    @PostMapping("/dummy/simulate-success")
    public ResponseEntity simulateDummySuccess(
            Authentication authentication,
            @RequestParam String orderId,
            @RequestParam(required = false) String plan
    ) {
        return ResponseEntity.ok(paymentService.generateDummyCheckoutPayload(
                authentication.getName(), orderId, plan
        ));
    }
}
