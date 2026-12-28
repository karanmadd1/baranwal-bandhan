package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.ProfileImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProfileImageRepository extends JpaRepository<ProfileImage, Long> {

    List<ProfileImage> findByProfile(Profile profile);

    long countByProfile(Profile profile);

    Optional<ProfileImage> findByIdAndProfile(Long id, Profile profile);

    @Modifying
    @Query("UPDATE ProfileImage pi SET pi.isPrimary = false WHERE pi.profile = :profile")
    void clearPrimaryForProfile(Profile profile);
}
