package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.ProfileImage;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.ProfileImageRepository;
import com.baranwalbandhan.metrimonial.repository.ProfileRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.ProfileImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfileImageServiceImpl implements ProfileImageService {

    private final ProfileImageRepository profileImageRepository;
    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.max-images:5}")
    private int maxImages;

    @Override
    @Transactional
    public List<ProfileImage> uploadImages(String email, List<MultipartFile> files) {
        Profile profile = getProfileByEmail(email);

        long existing = profileImageRepository.countByProfile(profile);
        if (existing + files.size() > maxImages)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Cannot upload more than " + maxImages + " images. Currently have " + existing);

        List<ProfileImage> saved = new ArrayList<>();
        for (MultipartFile file : files) {
            validateImageFile(file);
            ProfileImage image = new ProfileImage();
            image.setImageData(encodeToBase64(file));
            image.setContentType(file.getContentType());
            image.setProfile(profile);
            image.setPrimary(existing == 0 && saved.isEmpty());
            saved.add(profileImageRepository.save(image));
        }
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfileImage> getImages(Long profileId) {
        Profile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
        return profileImageRepository.findByProfile(profile);
    }

    @Override
    @Transactional
    public String deleteImage(String email, Long imageId) {
        Profile profile = getProfileByEmail(email);
        ProfileImage image = profileImageRepository.findByIdAndProfile(imageId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
        profileImageRepository.delete(image);
        return "Image deleted successfully";
    }

    @Override
    @Transactional
    public String setPrimary(String email, Long imageId) {
        Profile profile = getProfileByEmail(email);
        ProfileImage image = profileImageRepository.findByIdAndProfile(imageId, profile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
        profileImageRepository.clearPrimaryForProfile(profile);
        image.setPrimary(true);
        profileImageRepository.save(image);
        return "Primary image updated";
    }

    private String encodeToBase64(MultipartFile file) {
        try {
            return Base64.getEncoder().encodeToString(file.getBytes());
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to process image");
        }
    }

    private Profile getProfileByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return profileRepository.findByUser(user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private void validateImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image files are allowed");
        if (file.getSize() > 5 * 1024 * 1024)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File size must be under 5MB");
    }
}
