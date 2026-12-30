package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long>, JpaSpecificationExecutor<Profile> {

    Optional<Profile> findByUser(User user);

    Optional<Profile> findByUserEmail(String email);

    Page<Profile> findByCityContainingIgnoreCase(String city, Pageable pageable);

    Optional<Profile> findByUserId(Long userId);
}