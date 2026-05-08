package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.response.OrderResponse;

public interface PaymentService {

    OrderResponse createOrder(int amount);

    String verifyPayment(String orderId, String paymentId, String signature);
}
