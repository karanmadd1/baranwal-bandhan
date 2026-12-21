package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.entity.Profile;

import java.util.List;

public interface ProfileService {

    String createProfile(ProfileRequest request, String email);

    List<Profile> getAllProfiles();

    Profile getProfileById(Long id);

    String updateMyProfile(ProfileRequest request, String email);
}