package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.ContactViewLog;
import com.baranwalbandhan.metrimonial.entity.User;

import java.util.List;

public interface AdminService {

    List<User> getAllUsers();

    String activateUser(Long userId);

    String deactivateUser(Long userId);

    String makePremium(Long userId);

    String removePremium(Long userId);

    List<ContactViewLog> getAllContactLogs();
}
