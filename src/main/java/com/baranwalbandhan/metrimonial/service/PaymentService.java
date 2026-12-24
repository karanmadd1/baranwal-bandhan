package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.PaymentOrder;
import com.baranwalbandhan.metrimonial.entity.Subscription;

import java.util.List;
import java.util.Map;

public interface PaymentService {

    Map<String, Object> createOrder(String email, int amountInr, String plan);

    Subscription verifyAndActivateSubscription(
            String email,
            String orderId,
            String paymentId,
            String signature,
            String plan
    );

    List<PaymentOrder> getPaymentHistory(String email);

    /**
     * Helper for DUMMY mode only: generates a valid local HMAC signature
     * so you can test /verify in Postman or a mock checkout UI.
     */
    Map<String, String> generateDummyCheckoutPayload(String email, String orderId, String plan);
}
