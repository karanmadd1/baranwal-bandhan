package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.entity.ProfileImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ProfileImageService {

    List<ProfileImage> uploadImages(String email, List<MultipartFile> files);

    List<ProfileImage> getImages(Long profileId);

    String deleteImage(String email, Long imageId);

    String setPrimary(String email, Long imageId);
}
