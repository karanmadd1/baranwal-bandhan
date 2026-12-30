package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.ProfileImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfileImageRepository extends JpaRepository<ProfileImage, Long> {

    // Get all images belonging to a profile
    List<ProfileImage> findByProfile(Profile profile);

    // Count images belonging to a profile
    long countByProfile(Profile profile);

    // Find an image only if it belongs to the given profile
    Optional<ProfileImage> findByIdAndProfile(Long id, Profile profile);

    // Get the primary image of a profile
    Optional<ProfileImage> findByProfileAndPrimaryTrue(Profile profile);

    // Remove the primary flag from all images of a profile
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE ProfileImage pi
            SET pi.primary = false
            WHERE pi.profile = :profile
            """)
    int clearPrimaryForProfile(@Param("profile") Profile profile);
}