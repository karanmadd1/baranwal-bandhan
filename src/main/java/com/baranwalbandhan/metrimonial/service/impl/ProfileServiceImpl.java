package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.request.ProfileRequest;
import com.baranwalbandhan.metrimonial.dto.response.ProfileImageResponse;
import com.baranwalbandhan.metrimonial.dto.response.ProfileResponse;
import com.baranwalbandhan.metrimonial.dto.response.ProfileSearchResponse;
import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.ProfileImage;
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

    // =====================================================
    // 1. CREATE PROFILE
    // =====================================================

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

    // =====================================================
    // 2. GET ALL PROFILES
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public List<Profile> getAllProfiles() {

        return profileRepository.findAll();
    }

    // =====================================================
    // 3. GET PROFILE BY ID
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Profile getProfileById(Long id) {

        return profileRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    // =====================================================
    // 4. UPDATE MY PROFILE
    // =====================================================

    @Override
    @Transactional
    public String updateMyProfile(ProfileRequest request, String email) {

        User user = getUserByEmail(email);

        Profile profile = profileRepository.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        updateProfileFields(profile, request);

        profileRepository.save(profile);

        return "Profile updated successfully";
    }

    // =====================================================
    // 5. GET MY PROFILE
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(String email) {

        User user = getUserByEmail(email);

        Profile profile = profileRepository.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        return convertToResponse(profile);
    }

    // =====================================================
    // 6. DELETE MY PROFILE
    // =====================================================

    @Override
    @Transactional
    public String deleteMyProfile(String email) {

        User user = getUserByEmail(email);

        Profile profile = profileRepository.findByUser(user).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        profileRepository.delete(profile);

        return "Profile deleted successfully";
    }

    // =====================================================
    // 7. PAGINATED PROFILES
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<ProfileSearchResponse> getPaginatedProfiles(int page, int size) {

        Pageable pageable = createPageable(page, size);

        return profileRepository.findAll(pageable).map(this::convertToSearchResponse);
    }

    // =====================================================
    // 8. SEARCH PROFILES BY CITY
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public Page<ProfileSearchResponse> searchProfiles(String city, int page, int size) {

        Pageable pageable = createPageable(page, size);

        if (city == null || city.isBlank()) {

            return profileRepository.findAll(pageable).map(this::convertToSearchResponse);
        }

        return profileRepository.findByCityContainingIgnoreCase(city.trim(), pageable).map(this::convertToSearchResponse);
    }

    // =====================================================
    // 9. GET PROFILE DETAILS
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getProfileDetails(Long id) {

        Profile profile = getProfileById(id);

        return convertToResponse(profile);
    }

    // =====================================================
    // 10. FILTER PROFILES
    // =====================================================
    @Override
    @Transactional(readOnly = true)
    public Page<ProfileSearchResponse> filterProfiles(String city, String gender, Integer minAge, Integer maxAge, String profession, int page, int size) {

        Pageable pageable = createPageable(page, size);

        return profileRepository.findAll(ProfileSpecification.withFilters(city, gender, minAge, maxAge, profession), pageable).map(this::convertToSearchResponse);
    }

    private ProfileImageResponse convertImageToResponse(ProfileImage image) {

        return ProfileImageResponse.builder().id(image.getId()).imageData(image.getImageData()).contentType(image.getContentType()).primary(image.isPrimary()).build();
    }

    // =====================================================
    // 11. GET USER BY EMAIL
    // =====================================================

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    // =====================================================
    // 12. UPDATE ALL PROFILE FIELDS
    // =====================================================

    private void updateProfileFields(Profile profile, ProfileRequest request) {

        // BASIC PERSONAL INFORMATION

        profile.setAge(request.getAge());
        profile.setGender(request.getGender());
        profile.setDateOfBirth(request.getDateOfBirth());
        profile.setHeight(request.getHeight());
        profile.setWeight(request.getWeight());
        profile.setComplexion(request.getComplexion());
        profile.setBloodGroup(request.getBloodGroup());
        profile.setMaritalStatus(request.getMaritalStatus());
        profile.setMotherTongue(request.getMotherTongue());

        // RELIGION AND COMMUNITY

        profile.setReligion(request.getReligion());
        profile.setCaste(request.getCaste());
        profile.setSubCaste(request.getSubCaste());
        profile.setGotra(request.getGotra());
        profile.setManglik(request.getManglik());

        // EDUCATION AND CAREER

        profile.setEducation(request.getEducation());
        profile.setProfession(request.getProfession());
        profile.setEmploymentType(request.getEmploymentType());
        profile.setAnnualIncome(request.getAnnualIncome());
        profile.setWorkLocation(request.getWorkLocation());

        // LOCATION

        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setNativeCity(request.getNativeCity());

        // FAMILY INFORMATION

        profile.setFatherName(request.getFatherName());
        profile.setFatherOccupation(request.getFatherOccupation());
        profile.setMotherName(request.getMotherName());
        profile.setMotherOccupation(request.getMotherOccupation());
        profile.setSiblings(request.getSiblings());
        profile.setFamilyType(request.getFamilyType());
        profile.setFamilyStatus(request.getFamilyStatus());

        // BIOGRAPHY

        profile.setBio(request.getBio());

        // IMPORTANT:
        // Images are managed separately.
        // Do not clear or replace profile.getImages() here.
    }

    // =====================================================
    // 13. CONVERT ENTITY TO RESPONSE DTO
    // =====================================================

    private ProfileResponse convertToResponse(Profile profile) {

        ProfileResponse response = new ProfileResponse();

        response.setId(profile.getId());

        // BASIC PERSONAL INFORMATION

        response.setAge(profile.getAge());
        response.setGender(profile.getGender());
        response.setDateOfBirth(profile.getDateOfBirth());
        response.setHeight(profile.getHeight());
        response.setWeight(profile.getWeight());
        response.setComplexion(profile.getComplexion());
        response.setBloodGroup(profile.getBloodGroup());
        response.setMaritalStatus(profile.getMaritalStatus());
        response.setMotherTongue(profile.getMotherTongue());

        // RELIGION AND COMMUNITY

        response.setReligion(profile.getReligion());
        response.setCaste(profile.getCaste());
        response.setSubCaste(profile.getSubCaste());
        response.setGotra(profile.getGotra());
        response.setManglik(profile.getManglik());

        // EDUCATION AND CAREER

        response.setEducation(profile.getEducation());
        response.setProfession(profile.getProfession());
        response.setEmploymentType(profile.getEmploymentType());
        response.setAnnualIncome(profile.getAnnualIncome());
        response.setWorkLocation(profile.getWorkLocation());

        // LOCATION

        response.setCity(profile.getCity());
        response.setState(profile.getState());
        response.setNativeCity(profile.getNativeCity());

        // FAMILY INFORMATION

        response.setFatherName(profile.getFatherName());
        response.setFatherOccupation(profile.getFatherOccupation());
        response.setMotherName(profile.getMotherName());
        response.setMotherOccupation(profile.getMotherOccupation());
        response.setSiblings(profile.getSiblings());
        response.setFamilyType(profile.getFamilyType());
        response.setFamilyStatus(profile.getFamilyStatus());

        // BIOGRAPHY

        response.setBio(profile.getBio());

        List<ProfileImageResponse> images = profile.getImages().stream().map(this::convertImageToResponse).toList();

        response.setImages(images);

        ProfileImageResponse primaryImage = images.stream().filter(ProfileImageResponse::isPrimary).findFirst().orElse(null);

        response.setPrimaryImage(primaryImage);

        return response;
    }

    // =====================================================
    // 14. PAGINATION HELPER
    // =====================================================

    private Pageable createPageable(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination parameters");
        }

        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
    }

    private ProfileSearchResponse convertToSearchResponse(Profile profile) {

        ProfileSearchResponse response = new ProfileSearchResponse();

        response.setId(profile.getId());
        response.setAge(profile.getAge());
        response.setGender(profile.getGender());
        response.setCity(profile.getCity());
        response.setState(profile.getState());
        response.setProfession(profile.getProfession());
        response.setEducation(profile.getEducation());
        response.setMaritalStatus(profile.getMaritalStatus());
        response.setHeight(profile.getHeight());
        response.setCaste(profile.getCaste());
        response.setGotra(profile.getGotra());

        ProfileImageResponse primaryImage = profile.getImages().stream().filter(ProfileImage::isPrimary).findFirst().map(this::convertImageToResponse).orElse(null);

        response.setPrimaryImage(primaryImage);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getProfileByUserId(Long userId) {

        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Profile not found for user ID: " + userId
                        )
                );

        return convertToResponse(profile);
    }
}