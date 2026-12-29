package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendOtpEmail(String toEmail, String otp, String name) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Baranwal Bandhan - Password Reset OTP");
        message.setText(
                "Dear " + name + ",\n\n" +
                "You requested to reset your password on Baranwal Bandhan.\n\n" +
                "Your OTP is: " + otp + "\n\n" +
                "This OTP is valid for 10 minutes only.\n" +
                "Do not share this OTP with anyone.\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "Regards,\n" +
                "Baranwal Bandhan Team"
        );
        mailSender.send(message);
    }
}
