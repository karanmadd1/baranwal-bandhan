package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.dto.response.ContactResponse;
import com.baranwalbandhan.metrimonial.entity.ContactViewLog;
import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.ContactViewLogRepository;
import com.baranwalbandhan.metrimonial.repository.ProfileRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContactViewLogRepository logRepository;

    @Autowired
    private NotificationServiceImpl notificationService;

    @Autowired
    private SubscriptionServiceImpl subscriptionService;

    @Override
    public String createProfile(ProfileRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Profile profile = new Profile();
        profile.setAge(request.getAge());
        profile.setProfession(request.getProfession());
        profile.setCity(request.getCity());
        profile.setBio(request.getBio());
        profile.setGender(request.getGender());
        profile.setUser(user);

        profileRepository.save(profile);

        return "Profile created successfully";
    }

    @Override
    public List<Profile> getAllProfiles() {
        return profileRepository.findAll();
    }

    @Override
    public Profile getProfileById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
    }

    @Override
    public String updateMyProfile(ProfileRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Profile profile = profileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        profile.setAge(request.getAge());
        profile.setGender(request.getGender());
        profile.setProfession(request.getProfession());
        profile.setCity(request.getCity());
        profile.setBio(request.getBio());

        profileRepository.save(profile);

        return "Profile updated successfully";
    }

    @Override
    public String deleteMyProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Profile profile = profileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        profileRepository.delete(profile);

        return "Profile deleted successfully";
    }

    @Override
    public Profile getMyProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return profileRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
    }


    @Override
    public List<Profile> searchProfiles(String city) {

        if (city == null || city.isEmpty()) {
            return profileRepository.findAll();
        }
        return profileRepository.findByCityContainingIgnoreCase(city);
    }

    @Override
    public ContactResponse getContact(Long profileId, String email) {

        Profile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        User viewer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (subscriptionService.isPremium(viewer.getEmail())) {

            ContactViewLog log = new ContactViewLog();
            log.setViewerEmail(viewer.getEmail());
            log.setTargetEmail(profile.getUser().getEmail());
            log.setViewedAt(java.time.LocalDateTime.now());

            logRepository.save(log);

            return new ContactResponse(profile.getUser().getPhone());
        }

        notificationService.createNotification(
                "admin@gmail.com",
                "User " + viewer.getEmail() + " viewed contact of " + profile.getUser().getEmail()
        );

        return new ContactResponse("9999999999"); // admin number
    }


}