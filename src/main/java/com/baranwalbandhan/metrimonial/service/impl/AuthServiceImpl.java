package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.request.ForgotPasswordRequest;
import com.baranwalbandhan.metrimonial.dto.request.LoginRequest;
import com.baranwalbandhan.metrimonial.dto.request.RegisterRequest;
import com.baranwalbandhan.metrimonial.dto.request.ResetPasswordRequest;
import com.baranwalbandhan.metrimonial.dto.response.AuthResponse;
import com.baranwalbandhan.metrimonial.entity.PasswordResetOtp;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.exception.CustomException;
import com.baranwalbandhan.metrimonial.repository.PasswordResetOtpRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import com.baranwalbandhan.metrimonial.service.AuthService;
import com.baranwalbandhan.metrimonial.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordResetOtpRepository otpRepository;

    @Autowired
    private EmailService emailService;

    @Override
    public String register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent())
            throw new CustomException("Email already registered. Please login.", HttpStatus.CONFLICT);

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setPremium(false);
        user.setActive(true);
        userRepository.save(user);

        return "User registered successfully";
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException("No account found with this email.", HttpStatus.NOT_FOUND));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword()))
            throw new CustomException("Invalid password. Please try again.", HttpStatus.UNAUTHORIZED);

        if (!user.isActive())
            throw new CustomException("Your account is not activated. Please contact support.", HttpStatus.FORBIDDEN);

        String token = jwtUtil.generateToken(user.getEmail());
        return new AuthResponse(token, user.getRole());
    }

    @Override
    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException("No account found with this email.", HttpStatus.NOT_FOUND));

        otpRepository.deleteByEmail(request.getEmail());
        otpRepository.flush();

        String otp = String.format("%06d", new Random().nextInt(999999));

        PasswordResetOtp resetOtp = PasswordResetOtp.builder()
                .email(request.getEmail())
                .otp(otp)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build();

        otpRepository.save(resetOtp);
        emailService.sendOtpEmail(request.getEmail(), otp, user.getName());

        return "OTP sent to your registered email. Valid for 10 minutes.";
    }

    @Override
    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        PasswordResetOtp resetOtp = otpRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException("No OTP requested for this email. Please request a new one.", HttpStatus.BAD_REQUEST));

        if (LocalDateTime.now().isAfter(resetOtp.getExpiresAt()))
            throw new CustomException("OTP has expired. Please request a new one.", HttpStatus.BAD_REQUEST);

        if (!resetOtp.getOtp().equals(request.getOtp()))
            throw new CustomException("Invalid OTP. Please check and try again.", HttpStatus.BAD_REQUEST);

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new CustomException("User not found.", HttpStatus.NOT_FOUND));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        otpRepository.deleteByEmail(request.getEmail());

        return "Password reset successfully. You can now login with your new password.";
    }
}
