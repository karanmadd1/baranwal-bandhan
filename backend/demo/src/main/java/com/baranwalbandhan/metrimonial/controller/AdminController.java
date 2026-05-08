package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.entity.ContactViewLog;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import com.baranwalbandhan.metrimonial.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtil jwtUtil;

    // 🔐 Check admin manually (basic version)
    private void checkAdmin(String token) {
        String email = jwtUtil.extractEmail(token.substring(7));

        // you can enhance this later
        if (!email.equals("admin@gmail.com")) {
            throw new RuntimeException("Unauthorized: Admin only");
        }
    }

    @GetMapping("/users")
    public List<User> getAllUsers(@RequestHeader("Authorization") String token) {
        checkAdmin(token);
        return adminService.getAllUsers();
    }

    @PutMapping("/users/{id}/activate")
    public String activateUser(@PathVariable Long id,
                               @RequestHeader("Authorization") String token) {
        checkAdmin(token);
        return adminService.activateUser(id);
    }

    @PutMapping("/users/{id}/deactivate")
    public String deactivateUser(@PathVariable Long id,
                                 @RequestHeader("Authorization") String token) {
        checkAdmin(token);
        return adminService.deactivateUser(id);
    }

    @PutMapping("/users/{id}/premium")
    public String makePremium(@PathVariable Long id,
                              @RequestHeader("Authorization") String token) {
        checkAdmin(token);
        return adminService.makePremium(id);
    }

    @DeleteMapping("/users/{id}/premium")
    public String removePremium(@PathVariable Long id,
                                @RequestHeader("Authorization") String token) {
        checkAdmin(token);
        return adminService.removePremium(id);
    }

    @GetMapping("/logs")
    public List<ContactViewLog> getLogs(@RequestHeader("Authorization") String token) {
        checkAdmin(token);
        return adminService.getAllContactLogs();
    }
}
