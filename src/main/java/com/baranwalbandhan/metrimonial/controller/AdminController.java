package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.dto.response.AdminDashboardResponse;
import com.baranwalbandhan.metrimonial.dto.response.AdminUserResponse;
import com.baranwalbandhan.metrimonial.entity.ContactViewLog;
import com.baranwalbandhan.metrimonial.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {

        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}/activate")
    public ResponseEntity<String> activateUser(@PathVariable Long id) {

        return ResponseEntity.ok(adminService.activateUser(id));
    }

    @PutMapping("/users/{id}/deactivate")
    public ResponseEntity<String> deactivateUser(@PathVariable Long id) {

        return ResponseEntity.ok(adminService.deactivateUser(id));
    }

    @PutMapping("/users/{id}/premium")
    public ResponseEntity<String> grantPremium(@PathVariable Long id) {

        return ResponseEntity.ok(adminService.grantPremium(id));
    }

    @DeleteMapping("/users/{id}/premium")
    public ResponseEntity<String> revokePremium(@PathVariable Long id) {

        return ResponseEntity.ok(adminService.revokePremium(id));
    }

    @GetMapping("/logs")
    public ResponseEntity<List<ContactViewLog>> getContactLogs() {

        return ResponseEntity.ok(adminService.getContactLogs());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboard() {

        return ResponseEntity.ok(adminService.getDashboard());
    }
}