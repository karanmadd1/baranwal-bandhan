package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.constant.InterestStatus;
import com.baranwalbandhan.metrimonial.entity.Interest;
import com.baranwalbandhan.metrimonial.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface InterestRepository extends JpaRepository<Interest, Long> {

    // check if interest already exists between two users (either direction)
    Optional<Interest> findBySenderAndReceiver(User sender, User receiver);

    // all interests sent by a user
    List<Interest> findBySenderOrderBySentAtDesc(User sender);

    // all interests received by a user
    List<Interest> findByReceiverOrderBySentAtDesc(User receiver);

    // sent interests filtered by status
    List<Interest> findBySenderAndStatusOrderBySentAtDesc(User sender, InterestStatus status);

    // received interests filtered by status
    List<Interest> findByReceiverAndStatusOrderBySentAtDesc(User receiver, InterestStatus status);

    // mutual matches — both accepted each other
    @Query("SELECT i FROM Interest i WHERE i.sender = :user AND i.status = 'ACCEPTED' " +
           "AND EXISTS (SELECT i2 FROM Interest i2 WHERE i2.sender = i.receiver AND i2.receiver = :user AND i2.status = 'ACCEPTED')")
    List<Interest> findMutualMatches(User user);

    // counts
    long countBySenderAndStatus(User sender, InterestStatus status);
    long countByReceiverAndStatus(User receiver, InterestStatus status);
    long countBySender(User sender);
    long countByReceiver(User receiver);
}
