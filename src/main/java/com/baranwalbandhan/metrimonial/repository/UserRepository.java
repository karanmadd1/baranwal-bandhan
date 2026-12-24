package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // Count active users
    long countByIsActiveTrue();

    // Count premium users
    long countByIsPremiumTrue();
}