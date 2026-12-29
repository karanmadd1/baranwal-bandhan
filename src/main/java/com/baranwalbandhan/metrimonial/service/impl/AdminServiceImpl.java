package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.response.AdminDashboardResponse;
import com.baranwalbandhan.metrimonial.dto.response.AdminUserResponse;
import com.baranwalbandhan.metrimonial.entity.ContactViewLog;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.exception.CustomException;
import com.baranwalbandhan.metrimonial.repository.ContactViewLogRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ContactViewLogRepository contactViewLogRepository;

    private User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User not found with id: " + userId, HttpStatus.NOT_FOUND));
    }

    private AdminUserResponse convertToResponse(User user) {
        return new AdminUserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getPhone(), user.getRole(), user.isActive(), user.isPremium());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::convertToResponse).toList();
    }

    @Override
    @Transactional
    public String activateUser(Long userId) {
        User user = getUserById(userId);
        user.setActive(true);
        userRepository.save(user);
        return "User activated successfully";
    }

    @Override
    @Transactional
    public String deactivateUser(Long userId) {
        User user = getUserById(userId);
        if ("ADMIN".equalsIgnoreCase(user.getRole()))
            throw new CustomException("Admin accounts cannot be deactivated.", HttpStatus.FORBIDDEN);
        user.setActive(false);
        userRepository.save(user);
        return "User deactivated successfully";
    }

    @Override
    @Transactional
    public String grantPremium(Long userId) {
        User user = getUserById(userId);
        if (user.isPremium())
            throw new CustomException("User already has premium access.", HttpStatus.CONFLICT);
        user.setPremium(true);
        userRepository.save(user);
        return "Premium access granted successfully";
    }

    @Override
    @Transactional
    public String revokePremium(Long userId) {
        User user = getUserById(userId);
        if (!user.isPremium())
            throw new CustomException("User does not have premium access.", HttpStatus.CONFLICT);
        user.setPremium(false);
        userRepository.save(user);
        return "Premium access revoked successfully";
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContactViewLog> getContactLogs() {
        return contactViewLogRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByIsActiveTrue();
        long premiumUsers = userRepository.countByIsPremiumTrue();
        long inactiveUsers = totalUsers - activeUsers;
        return new AdminDashboardResponse(totalUsers, activeUsers, inactiveUsers, premiumUsers);
    }
}
