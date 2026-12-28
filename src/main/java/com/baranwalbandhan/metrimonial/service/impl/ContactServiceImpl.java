package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.dto.response.ContactResponse;
import com.baranwalbandhan.metrimonial.entity.*;
import com.baranwalbandhan.metrimonial.repository.*;
import com.baranwalbandhan.metrimonial.service.ContactService;
import com.baranwalbandhan.metrimonial.service.NotificationService;
import com.baranwalbandhan.metrimonial.util.MaskingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private static final int MAX_VIEWS = 100;
    private static final int NOTIFY_EVERY = 10;

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final ProfileImageRepository profileImageRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final ContactViewLogRepository contactViewLogRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public ContactResponse viewContact(String viewerEmail, Long targetProfileId) {

        // 1. load viewer and target
        User viewer = userRepository.findByEmail(viewerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        Profile targetProfile = profileRepository.findById(targetProfileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        User targetUser = targetProfile.getUser();

        // 2. if not premium → return masked data immediately
        if (!viewer.isPremium()) {
            return buildMaskedResponse(targetProfile, targetUser);
        }

        // 3. get active subscription
        Subscription subscription = subscriptionRepository
                .findFirstByEmailAndActiveTrueOrderByEndDateDesc(viewerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "No active subscription found"));

        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), subscription.getEndDate());

        // 4. check if already viewed this profile in this subscription period
        Optional<ContactViewLog> existingLog = contactViewLogRepository
                .findByViewerEmailAndTargetEmailAndSubscriptionId(
                        viewerEmail, targetUser.getEmail(), subscription.getId());

        long viewsUsed = contactViewLogRepository
                .countByViewerEmailAndSubscriptionId(viewerEmail, subscription.getId());

        // 5. if NOT already viewed → check limit and log it
        if (existingLog.isEmpty()) {
            if (viewsUsed >= MAX_VIEWS) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "You have exhausted your 100 contact views for this subscription period.");
            }

            // log this new view
            ContactViewLog log = new ContactViewLog();
            log.setViewerEmail(viewerEmail);
            log.setTargetEmail(targetUser.getEmail());
            log.setViewedAt(LocalDateTime.now());
            log.setSubscriptionId(subscription.getId());
            contactViewLogRepository.save(log);

            viewsUsed = viewsUsed + 1; // reflect new count
            sendNotificationsIfNeeded(viewerEmail, viewsUsed, daysRemaining);
        }

        long viewsRemaining = MAX_VIEWS - viewsUsed;

        // 6. fetch images
        List<ProfileImage> images = profileImageRepository.findByProfile(targetProfile);
        List<String> imageDataList = images.stream().map(ProfileImage::getImageData).toList();

        return ContactResponse.builder()
                .profileId(targetProfile.getId())
                .name(targetUser.getName())
                .email(targetUser.getEmail())
                .phone(targetUser.getPhone())
                .imageDataList(imageDataList)
                .isPremiumView(true)
                .viewsUsed(viewsUsed)
                .viewsRemaining(viewsRemaining)
                .premiumDaysRemaining(daysRemaining)
                .message(existingLog.isPresent()
                        ? "Already viewed — not counted again. " + viewsRemaining + " views left."
                        : viewsRemaining + " views remaining | " + daysRemaining + " premium days left.")
                .build();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void sendNotificationsIfNeeded(String email, long viewsUsed, long daysRemaining) {
        long viewsRemaining = MAX_VIEWS - viewsUsed;

        // notify every 10 views
        if (viewsUsed % NOTIFY_EVERY == 0) {
            notificationService.createNotification(email,
                    "You have used " + viewsUsed + " contact views. "
                            + viewsRemaining + " views remaining | "
                            + daysRemaining + " premium days left.",
                    "CONTACT_VIEW_MILESTONE");
        }

        // warn at 10 remaining
        if (viewsRemaining == 10) {
            notificationService.createNotification(email,
                    "⚠️ Only 10 contact views left in your current subscription!",
                    "CONTACT_VIEW_WARNING");
        }

        // warn at 5 days remaining
        if (daysRemaining == 5) {
            notificationService.createNotification(email,
                    "⚠️ Your premium subscription expires in 5 days!",
                    "SUBSCRIPTION_EXPIRY_WARNING");
        }
    }

    private ContactResponse buildMaskedResponse(Profile profile, User targetUser) {
        return ContactResponse.builder()
                .profileId(profile.getId())
                .name(targetUser.getName())
                .email(MaskingUtil.maskEmail(targetUser.getEmail()))
                .phone(MaskingUtil.maskPhone(targetUser.getPhone()))
                .imageDataList(List.of())
                .isPremiumView(false)
                .viewsUsed(0)
                .viewsRemaining(0)
                .premiumDaysRemaining(0)
                .message("Upgrade to premium to view full contact details and photos.")
                .build();
    }
}
