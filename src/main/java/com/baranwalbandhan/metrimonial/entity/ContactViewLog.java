package com.baranwalbandhan.metrimonial.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "contact_view_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactViewLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "viewer_email", nullable = false)
    private String viewerEmail;

    @Column(name = "target_email", nullable = false)
    private String targetEmail;

    @Column(name = "viewed_at", nullable = false)
    private LocalDateTime viewedAt;

    // tracks which subscription period this view belongs to
    @Column(name = "subscription_id", nullable = false)
    private Long subscriptionId;
}