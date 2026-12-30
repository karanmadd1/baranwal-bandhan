package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.dto.response.ProfileResponse;
import com.baranwalbandhan.metrimonial.dto.response.ProfileSearchResponse;
import com.baranwalbandhan.metrimonial.entity.Profile;
import org.springframework.data.domain.Page;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ProfileService {

    String createProfile(ProfileRequest request, String email);

    List<Profile> getAllProfiles();

    Profile getProfileById(Long id);

    String updateMyProfile(ProfileRequest request, String email);

    ProfileResponse getMyProfile(String email);

    // Delete authenticated user's profile
    String deleteMyProfile(String email);

    // Get paginated profiles
    Page<ProfileSearchResponse> getPaginatedProfiles(int page, int size);

    // Search profiles by city
    Page<ProfileSearchResponse> searchProfiles(String city, int page, int size);

    // Filter profiles by any combination of criteria
    Page<ProfileSearchResponse> filterProfiles(String city, String gender, Integer minAge, Integer maxAge, String profession, int page, int size);

    @Transactional(readOnly = true)
    ProfileResponse getProfileDetails(Long id);

    ProfileResponse getProfileByUserId(Long userId);

}