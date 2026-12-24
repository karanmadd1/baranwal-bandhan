package com.baranwalbandhan.metrimonial.dto.response;

public record AdminDashboardResponse(
        long totalUsers,
        long activeUsers,
        long inactiveUsers,
        long premiumUsers
) {
}