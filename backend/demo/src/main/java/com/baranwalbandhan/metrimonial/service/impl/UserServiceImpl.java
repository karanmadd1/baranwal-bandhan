package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public Page<User> getAllUsers(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size, Sort.by("id").descending()));
    }

    @Override
    public String activateUser(Long userId) {
        User user = getUserById(userId);
        user.setActive(true);
        userRepository.save(user);
        return "User activated";
    }

    @Override
    public String deactivateUser(Long userId) {
        User user = getUserById(userId);
        user.setActive(false);
        userRepository.save(user);
        return "User deactivated";
    }

    @Override
    public String makePremium(Long userId) {
        User user = getUserById(userId);
        user.setPremium(true);
        userRepository.save(user);
        return "User upgraded to premium";
    }

    @Override
    public String removePremium(Long userId) {
        User user = getUserById(userId);
        user.setPremium(false);
        userRepository.save(user);
        return "Premium removed";
    }

    @Override
    public boolean isUserActive(String email) {
        return getUserByEmail(email).isActive();
    }

    @Override
    public boolean isUserPremium(String email) {
        return getUserByEmail(email).isPremium();
    }
}