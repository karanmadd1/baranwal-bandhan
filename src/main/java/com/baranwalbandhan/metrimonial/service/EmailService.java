package com.baranwalbandhan.metrimonial.service;

public interface EmailService {
    void sendOtpEmail(String toEmail, String otp, String name);
}
