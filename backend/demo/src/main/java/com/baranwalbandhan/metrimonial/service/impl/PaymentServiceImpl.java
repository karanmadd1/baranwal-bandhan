package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.response.OrderResponse;
import com.baranwalbandhan.metrimonial.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Value("${razorpay.key}")
    private String key;

    @Value("${razorpay.secret}")
    private String secret;

    @Override
    public OrderResponse createOrder(int amount) {

        try {
            RazorpayClient client = new RazorpayClient(key, secret);

            JSONObject options = new JSONObject();
            options.put("amount", amount * 100);
            options.put("currency", "INR");

            Order order = client.orders.create(options);

            return new OrderResponse(
                    order.get("id"),
                    order.get("amount")
            );

        } catch (Exception e) {
            throw new RuntimeException("Payment order creation failed");
        }
    }

    @Override
    public String verifyPayment(String orderId, String paymentId, String signature) {

        try {
            String payload = orderId + "|" + paymentId;

            boolean isValid = Utils.verifySignature(payload, signature, secret);

            if (!isValid) {
                throw new RuntimeException("Invalid payment signature");
            }

            return "Payment verified successfully";

        } catch (Exception e) {
            throw new RuntimeException("Payment verification failed", e);
        }
    }
}