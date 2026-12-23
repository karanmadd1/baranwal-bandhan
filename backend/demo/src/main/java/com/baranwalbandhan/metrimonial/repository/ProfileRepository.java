package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    Optional<Profile> findByUser(User user);

    List<Profile> findByCityContainingIgnoreCase(String city);

    Page<Profile> findAll(Pageable pageable);
}