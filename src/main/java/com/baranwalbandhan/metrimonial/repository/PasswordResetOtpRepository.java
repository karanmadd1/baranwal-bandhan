package com.baranwalbandhan.metrimonial.repository;

import com.baranwalbandhan.metrimonial.entity.PasswordResetOtp;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp> findByEmail(String email);

    @Modifying
    @Query("DELETE FROM PasswordResetOtp o WHERE o.email = :email")
    void deleteByEmail(@Param("email") String email);
}
