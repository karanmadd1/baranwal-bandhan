package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByUser(User user);
}