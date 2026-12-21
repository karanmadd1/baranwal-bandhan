package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.request.ChangePasswordRequest;
import com.baranwalbandhan.metrimonial.dto.request.LoginRequest;
import com.baranwalbandhan.metrimonial.dto.request.RegisterRequest;
import com.baranwalbandhan.metrimonial.dto.response.AuthResponse;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import com.baranwalbandhan.metrimonial.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private NotificationServiceImpl notificationService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public String register(RegisterRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setPremium(false);

        userRepository.save(user);
        notificationService.createNotification(
                "admin@gmail.com",
                "New user registered: " + request.getEmail()
        );
        return "User registered successfully";
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtUtil.generateToken(user.getEmail());

        return new AuthResponse(token);
    }

    @Override
    public String changePassword(ChangePasswordRequest request, String email) {
        // 1. Get user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        // 2. Verify old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("Old password is incorrect");
        }
        // 3. Validate new password (basic check)
        if (request.getNewPassword().length() < 6) {
            throw new RuntimeException("Password must be at least 6 characters");
        }
        // 4. Encode new password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        // 5. Save
        userRepository.save(user);
        return "Password updated successfully";
    }


}