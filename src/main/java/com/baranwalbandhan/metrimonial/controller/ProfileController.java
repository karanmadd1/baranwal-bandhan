package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.dto.response.ContactResponse;
import com.baranwalbandhan.metrimonial.dto.response.ProfileResponse;
import com.baranwalbandhan.metrimonial.dto.response.ProfileSearchResponse;
import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.service.ContactService;
import com.baranwalbandhan.metrimonial.service.ProfileService;
import com.baranwalbandhan.metrimonial.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ContactService contactService;

    @PostMapping
    public String createProfile(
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

    @GetMapping("/search")
    public Page<ProfileSearchResponse> searchProfiles(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String profession,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return profileService.filterProfiles(city, gender, minAge, maxAge, profession, page, size);
    }

    @GetMapping("/{id}/contact")
    public ResponseEntity<ContactResponse> viewContact(
            @PathVariable Long id,
            Authentication authentication
    ) {
        return ResponseEntity.ok(contactService.viewContact(authentication.getName(), id));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ProfileResponse> getProfileByUserId(
            @PathVariable Long userId
    ) {

        return ResponseEntity.ok(
                profileService.getProfileByUserId(userId)
        );
    }
}