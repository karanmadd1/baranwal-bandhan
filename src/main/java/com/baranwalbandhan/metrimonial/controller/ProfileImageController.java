package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.entity.ProfileImage;
import com.baranwalbandhan.metrimonial.service.ProfileImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileImageController {

    private final ProfileImageService profileImageService;

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<ProfileImage>> uploadImages(
            @RequestPart("files") List<MultipartFile> files,
            Authentication authentication
    ) {
        return ResponseEntity.ok(profileImageService.uploadImages(authentication.getName(), files));
    }

    @GetMapping("/{profileId}/images")
    public ResponseEntity<List<ProfileImage>> getImages(@PathVariable Long profileId) {
        return ResponseEntity.ok(profileImageService.getImages(profileId));
    }

    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<String> deleteImage(
            @PathVariable Long imageId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(profileImageService.deleteImage(authentication.getName(), imageId));
    }

    @PutMapping("/images/{imageId}/primary")
    public ResponseEntity<String> setPrimary(
            @PathVariable Long imageId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(profileImageService.setPrimary(authentication.getName(), imageId));
    }
}
