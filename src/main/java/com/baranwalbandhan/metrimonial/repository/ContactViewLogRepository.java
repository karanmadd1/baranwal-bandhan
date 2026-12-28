package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.ContactViewLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContactViewLogRepository extends JpaRepository<ContactViewLog, Long> {

    // total unique views used in this subscription period
    long countByViewerEmailAndSubscriptionId(String viewerEmail, Long subscriptionId);

    // check if this exact profile was already viewed in this subscription period
    Optional<ContactViewLog> findByViewerEmailAndTargetEmailAndSubscriptionId(
            String viewerEmail, String targetEmail, Long subscriptionId);
}
