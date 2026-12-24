package com.baranwalbandhan.metrimonial.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    @Column(nullable = false)
    private String password;

    // USER / ADMIN
    @Column(nullable = false)
    private String role = "USER";

    // Premium subscription status
    @Column(name = "is_premium", nullable = false)
    private boolean isPremium = false;

    // Account activation status
    @Column(name = "is_active", nullable = false)
    private boolean isActive = false;
}