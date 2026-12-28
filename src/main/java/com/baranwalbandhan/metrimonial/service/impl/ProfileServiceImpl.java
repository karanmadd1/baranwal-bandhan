package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.dto.response.ProfileResponse;
import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.ProfileRepository;
import com.baranwalbandhan.metrimonial.repository.ProfileSpecification;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.ProfileService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ProfileServiceImpl(ProfileRepository profileRepository, UserRepository userRepository) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public String createProfile(ProfileRequest request, String email) {

        User user = getUserByEmail(email);

        if (profileRepository.findByUser(user).isPresent()) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "Profile already exists");
        }

        Profile profile = new Profile();

        updateProfileFields(profile, request);

        profile.setUser(user);

        profileRepository.save(profile);

        return "Profile created successfully";
    }

    @Override
    @Transactional(readOnly = true)
    public List<Profile> getAllProfiles() {

        return profileRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Profile getProfileById(Long id) {

        return profileRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }


    @Override
    @Transactional
    public String updateMyProfile(ProfileRequest request, String email) {

        User user = getUserByEmail(email);

        Profile profile = profileRepository.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        updateProfileFields(profile, request);

        profileRepository.save(profile);

        return "Profile updated successfully";
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(String email) {

        User user = getUserByEmail(email);

        Profile profile = profileRepository.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        return convertToResponse(profile);
    }

    @Override
    @Transactional
    public String deleteMyProfile(String email) {

        User user = getUserByEmail(email);

        Profile profile = profileRepository.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        profileRepository.delete(profile);

        return "Profile deleted successfully";
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProfileResponse> getPaginatedProfiles(int page, int size) {

        Pageable pageable = createPageable(page, size);

        return profileRepository.findAll(pageable).map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProfileResponse> searchProfiles(String city, int page, int size) {

        Pageable pageable = createPageable(page, size);

        if (city == null || city.isBlank()) {

            return profileRepository.findAll(pageable).map(this::convertToResponse);
        }

        return profileRepository.findByCityContainingIgnoreCase(city.trim(), pageable).map(this::convertToResponse);
    }


    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getProfileDetails(Long id) {

        Profile profile = getProfileById(id);

        return convertToResponse(profile);
    }

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private void updateProfileFields(Profile profile, ProfileRequest request) {

        profile.setAge(request.getAge());
        profile.setGender(request.getGender());
        profile.setProfession(request.getProfession());
        profile.setCity(request.getCity());
        profile.setBio(request.getBio());
    }

    private ProfileResponse convertToResponse(Profile profile) {

        return ProfileResponse.builder().id(profile.getId()).age(profile.getAge()).gender(profile.getGender()).profession(profile.getProfession()).city(profile.getCity()).bio(profile.getBio()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProfileResponse> filterProfiles(String city, String gender, Integer minAge, Integer maxAge, String profession, int page, int size) {
        Pageable pageable = createPageable(page, size);
        return profileRepository.findAll(
                ProfileSpecification.withFilters(city, gender, minAge, maxAge, profession),
                pageable
        ).map(this::convertToResponse);
    }

    private Pageable createPageable(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }

        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
    }
}