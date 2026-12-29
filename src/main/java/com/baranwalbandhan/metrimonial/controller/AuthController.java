package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.dto.request.ForgotPasswordRequest;
import com.baranwalbandhan.metrimonial.dto.request.LoginRequest;
import com.baranwalbandhan.metrimonial.dto.request.RegisterRequest;
import com.baranwalbandhan.metrimonial.dto.request.ResetPasswordRequest;
import com.baranwalbandhan.metrimonial.dto.response.AuthResponse;
import com.baranwalbandhan.metrimonial.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public String resetPassword(@RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }
}