package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findFirstByEmailAndActiveTrueOrderByEndDateDesc(String email);

    List<Subscription> findByEmailOrderByStartDateDesc(String email);

    List<Subscription> findByActiveTrueAndEndDateBefore(LocalDateTime now);

    List<Subscription> findByActiveTrueAndEndDateBetween(LocalDateTime start, LocalDateTime end);
}
