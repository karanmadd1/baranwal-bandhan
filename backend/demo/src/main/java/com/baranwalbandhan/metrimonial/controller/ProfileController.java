package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.dto.response.ContactResponse;
import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.repository.ProfileRepository;
import com.baranwalbandhan.metrimonial.service.ProfileService;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    @Autowired
    private ProfileService profileService;
    @Autowired
    ProfileRepository  profileRepository;
    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    public String createProfile(@Valid
            @RequestBody ProfileRequest request,
            @RequestHeader("Authorization") String token
    ) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return profileService.createProfile(request, email);
    }

    @GetMapping
    public List<Profile> getAllProfiles() {
        return profileService.getAllProfiles();
    }

    @GetMapping("/{id}")
    public Profile getProfile(@PathVariable Long id) {
        return profileService.getProfileById(id);
    }

    @PutMapping("/me")
    public String updateMyProfile(
            @RequestBody ProfileRequest request,
            @RequestHeader("Authorization") String token
    ) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return profileService.updateMyProfile(request, email);
    }

    @DeleteMapping("/me")
    public String deleteMyProfile(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return profileService.deleteMyProfile(email);
    }

    @GetMapping("/me")
    public Profile getMyProfile(@RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return profileService.getMyProfile(email);
    }

    @GetMapping("/search")
    public List<Profile> searchProfiles(@RequestParam(required = false) String city) {
        return profileService.searchProfiles(city);
    }

    @GetMapping("/{id}/contact")
    public ContactResponse getContact(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token
    ) {
        String email = jwtUtil.extractEmail(token.substring(7));
        return profileService.getContact(id, email);
    }

    @GetMapping
    public Page<Profile> getProfiles(
            @RequestParam int page,
            @RequestParam int size
    ) {
        return profileRepository.findAll(PageRequest.of(page, size));
    }
}