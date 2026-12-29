package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.request.ForgotPasswordRequest;
import com.baranwalbandhan.metrimonial.dto.request.LoginRequest;
import com.baranwalbandhan.metrimonial.dto.request.RegisterRequest;
import com.baranwalbandhan.metrimonial.dto.request.ResetPasswordRequest;
import com.baranwalbandhan.metrimonial.dto.response.AuthResponse;

public interface AuthService {

    String register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    String forgotPassword(ForgotPasswordRequest request);

    String resetPassword(ResetPasswordRequest request);
}