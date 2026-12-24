package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.response.AdminDashboardResponse;
import com.baranwalbandhan.metrimonial.dto.response.AdminUserResponse;
import com.baranwalbandhan.metrimonial.entity.ContactViewLog;

import java.util.List;

public interface AdminService {

    List<AdminUserResponse> getAllUsers();

    String activateUser(Long userId);

    String deactivateUser(Long userId);

    String grantPremium(Long userId);

    String revokePremium(Long userId);

    List<ContactViewLog> getContactLogs();

    AdminDashboardResponse getDashboard();
}