package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.PaymentOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    Optional<PaymentOrder> findByRazorpayOrderId(String razorpayOrderId);

    boolean existsByRazorpayPaymentId(String razorpayPaymentId);

    List<PaymentOrder> findByUserEmailOrderByCreatedAtDesc(String userEmail);
}
