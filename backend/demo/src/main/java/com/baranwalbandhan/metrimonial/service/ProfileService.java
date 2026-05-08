package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.dto.response.ContactResponse;
import com.baranwalbandhan.metrimonial.entity.Profile;

import java.util.List;

public interface ProfileService {

    String createProfile(ProfileRequest request, String email);

    List<Profile> getAllProfiles();

    Profile getProfileById(Long id);

    String updateMyProfile(ProfileRequest request, String email);

    String deleteMyProfile(String email);

    Profile getMyProfile(String email);

    List<Profile> searchProfiles(String city);

    ContactResponse getContact(Long profileId, String email);

}