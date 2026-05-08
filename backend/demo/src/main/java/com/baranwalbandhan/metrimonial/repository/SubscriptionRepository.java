package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findByEmailAndActiveTrue(String email);

    List<Subscription> findByActiveTrueAndEndDateBefore(LocalDateTime time);

    List<Subscription> findByActiveTrue();
}
