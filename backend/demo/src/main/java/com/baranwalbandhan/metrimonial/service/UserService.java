package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.User;
import org.springframework.data.domain.Page;

public interface UserService {

    User getUserById(Long id);

    User getUserByEmail(String email);

    Page<User> getAllUsers(int page, int size);

    String activateUser(Long userId);

    String deactivateUser(Long userId);

    String makePremium(Long userId);

    String removePremium(Long userId);

    boolean isUserActive(String email);

    boolean isUserPremium(String email);
}