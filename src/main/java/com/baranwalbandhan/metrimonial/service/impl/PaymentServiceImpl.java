package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.entity.PaymentOrder;
import com.baranwalbandhan.metrimonial.entity.Subscription;
import com.baranwalbandhan.metrimonial.exception.CustomException;
import com.baranwalbandhan.metrimonial.repository.PaymentOrderRepository;
import com.baranwalbandhan.metrimonial.service.PaymentService;
import com.baranwalbandhan.metrimonial.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final String DUMMY_SECRET = "dummy-local-secret";

    private final PaymentOrderRepository paymentOrderRepository;
    private final SubscriptionService subscriptionService;

    @Value("${app.payment.provider:DUMMY}")
    private String provider;

    @Value("${razorpay.key:}")
    private String razorpayKey;

    @Value("${razorpay.secret:}")
    private String razorpaySecret;

    public PaymentServiceImpl(
            PaymentOrderRepository paymentOrderRepository,
            SubscriptionService subscriptionService
    ) {
        this.paymentOrderRepository = paymentOrderRepository;
        this.subscriptionService = subscriptionService;
    }

    @Override
    @Transactional
    public Map<String, Object> createOrder(String email, int amountInr, String plan) {
        if (amountInr <= 0) {
            throw new CustomException("Amount must be greater than 0", HttpStatus.BAD_REQUEST);
        }
        String normalizedPlan = normalizePlan(plan);
        String mode = provider.trim().toUpperCase(Locale.ROOT);
        int amountPaise = amountInr * 100;

        String orderId;
        if ("RAZORPAY".equals(mode)) {
            orderId = createRazorpayOrderId(amountPaise, normalizedPlan);
        } else {
            orderId = "order_dummy_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        }

        PaymentOrder order = PaymentOrder.builder()
                .userEmail(email)
                .plan(normalizedPlan)
                .amountInr(amountInr)
                .amountPaise(amountPaise)
                .currency("INR")
                .provider(mode)
                .status("CREATED")
                .razorpayOrderId(orderId)
                .createdAt(LocalDateTime.now())
                .build();

        paymentOrderRepository.save(order);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", orderId);
        response.put("orderId", orderId);
        response.put("amount", amountPaise);
        response.put("currency", "INR");
        response.put("provider", mode);
        response.put("key", "RAZORPAY".equals(mode) ? razorpayKey : "rzp_dummy_key");
        return response;
    }

    @Override
    @Transactional
    public Subscription verifyAndActivateSubscription(
            String email,
            String orderId,
            String paymentId,
            String signature,
            String plan
    ) {
        if (orderId == null || orderId.isBlank() || paymentId == null || paymentId.isBlank()) {
            throw new CustomException("orderId and paymentId are required", HttpStatus.BAD_REQUEST);
        }

        PaymentOrder order = paymentOrderRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new CustomException("Order not found", HttpStatus.NOT_FOUND));

        if (!order.getUserEmail().equalsIgnoreCase(email)) {
            throw new CustomException("Unauthorized: Order belongs to another user", HttpStatus.FORBIDDEN);
        }

        // Duplicate payment prevention (same paymentId already processed or order already PAID)
        if ("PAID".equalsIgnoreCase(order.getStatus()) || paymentOrderRepository.existsByRazorpayPaymentId(paymentId)) {
            throw new CustomException("Duplicate payment: already verified", HttpStatus.CONFLICT);
        }

        String secretToUse = "RAZORPAY".equalsIgnoreCase(order.getProvider()) ? razorpaySecret : DUMMY_SECRET;
        String expectedSignature = hmacSha256Hex(orderId + "|" + paymentId, secretToUse);

        if (signature == null || !constantTimeEquals(expectedSignature, signature.trim())) {
            order.setStatus("FAILED");
            paymentOrderRepository.save(order);
            throw new CustomException("Invalid payment signature", HttpStatus.BAD_REQUEST);
        }

        order.setRazorpayPaymentId(paymentId);
        order.setStatus("PAID");
        order.setVerifiedAt(LocalDateTime.now());

        try {
            paymentOrderRepository.saveAndFlush(order);
        } catch (DataIntegrityViolationException ex) {
            throw new CustomException("Duplicate payment: already verified", HttpStatus.CONFLICT);
        }

        String planToActivate = (plan != null && !plan.isBlank()) ? normalizePlan(plan) : order.getPlan();
        return subscriptionService.buySubscription(email, planToActivate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentOrder> getPaymentHistory(String email) {
        return paymentOrderRepository.findByUserEmailOrderByCreatedAtDesc(email);
    }

    @Override
    public Map<String, String> generateDummyCheckoutPayload(String email, String orderId, String plan) {
        if (!"DUMMY".equalsIgnoreCase(provider.trim())) {
            throw new CustomException("Dummy checkout helper is disabled in RAZORPAY mode", HttpStatus.FORBIDDEN);
        }
        PaymentOrder order = paymentOrderRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new CustomException("Order not found", HttpStatus.NOT_FOUND));

        if (!order.getUserEmail().equalsIgnoreCase(email)) {
            throw new CustomException("Unauthorized: Order belongs to another user", HttpStatus.FORBIDDEN);
        }

        String paymentId = "pay_dummy_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String signature = hmacSha256Hex(orderId + "|" + paymentId, DUMMY_SECRET);
        String resolvedPlan = (plan != null && !plan.isBlank()) ? normalizePlan(plan) : order.getPlan();

        return Map.of(
                "orderId", orderId,
                "paymentId", paymentId,
                "signature", signature,
                "plan", resolvedPlan
        );
    }

    private String createRazorpayOrderId(int amountPaise, String plan) {
        // Wire com.razorpay.RazorpayClient here when switching app.payment.provider=RAZORPAY.
        // Example:
        // RazorpayClient client = new RazorpayClient(razorpayKey, razorpaySecret);
        // JSONObject options = new JSONObject();
        // options.put("amount", amountPaise);
        // options.put("currency", "INR");
        // options.put("receipt", plan + "_" + System.currentTimeMillis());
        // Order order = client.orders.create(options);
        // return order.get("id");
        throw new CustomException("Payment order creation failed: Razorpay SDK client not wired", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private String normalizePlan(String plan) {
        String normalized = plan.trim().toUpperCase(Locale.ROOT);
        if (!"MONTHLY".equals(normalized) && !"YEARLY".equals(normalized)) {
            throw new CustomException("Invalid subscription plan: " + plan, HttpStatus.BAD_REQUEST);
        }
        return normalized;
    }

    private String hmacSha256Hex(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(raw);
        } catch (Exception e) {
            throw new CustomException("Signature calculation failed", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean constantTimeEquals(String a, String b) {
        byte[] aBytes = a.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        byte[] bBytes = b.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);
        if (aBytes.length != bBytes.length) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < aBytes.length; i++) {
            result |= aBytes[i] ^ bBytes[i];
        }
        return result == 0;
    }
}
