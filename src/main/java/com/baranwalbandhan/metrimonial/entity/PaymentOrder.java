package com.baranwalbandhan.metrimonial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "payment_order",
        indexes = {
                @Index(name = "idx_payment_user_email", columnList = "user_email"),
                @Index(name = "idx_payment_order_id", columnList = "razorpay_order_id", unique = true)
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_email", nullable = false)
    private String userEmail;

    @Column(nullable = false)
    private String plan; // MONTHLY / YEARLY

    @Column(nullable = false)
    private int amountInr;

    @Column(nullable = false)
    private int amountPaise;

    @Column(nullable = false)
    private String currency; // INR

    @Column(nullable = false)
    private String provider; // DUMMY / RAZORPAY

    @Column(nullable = false)
    private String status; // CREATED / PAID / FAILED

    @Column(name = "razorpay_order_id", nullable = false, unique = true)
    private String razorpayOrderId;

    @Column(name = "razorpay_payment_id", unique = true)
    private String razorpayPaymentId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;
}
