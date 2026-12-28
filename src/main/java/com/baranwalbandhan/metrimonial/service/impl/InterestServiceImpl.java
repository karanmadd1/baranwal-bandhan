package com.baranwalbandhan.metrimonial.service.impl;

import com.baranwalbandhan.metrimonial.constant.InterestStatus;
import com.baranwalbandhan.metrimonial.dto.response.InterestResponse;
import com.baranwalbandhan.metrimonial.dto.response.InterestStatsResponse;
import com.baranwalbandhan.metrimonial.entity.Interest;
import com.baranwalbandhan.metrimonial.entity.Profile;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.InterestRepository;
import com.baranwalbandhan.metrimonial.repository.ProfileRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.InterestService;
import com.baranwalbandhan.metrimonial.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InterestServiceImpl implements InterestService {

    private final InterestRepository interestRepository;
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public InterestResponse sendInterest(String senderEmail, Long targetProfileId, String message) {
        User sender = getUserByEmail(senderEmail);
        Profile targetProfile = getProfileById(targetProfileId);
        User receiver = targetProfile.getUser();

        // cannot send interest to yourself
        if (sender.getId().equals(receiver.getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot send interest to yourself");

        // check if interest already exists in either direction
        if (interestRepository.findBySenderAndReceiver(sender, receiver).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already sent interest to this profile");

        if (interestRepository.findBySenderAndReceiver(receiver, sender).isPresent())
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This user has already sent you an interest. Check received interests.");

        Interest interest = Interest.builder()
                .sender(sender)
                .receiver(receiver)
                .status(InterestStatus.PENDING)
                .message(message)
                .sentAt(LocalDateTime.now())
                .build();

        Interest saved = interestRepository.save(interest);

        // notify receiver
        notificationService.createNotification(
                receiver.getEmail(),
                sender.getName() + " has sent you an interest request!",
                "INTEREST_RECEIVED"
        );

        return toResponse(saved);
    }

    @Override
    @Transactional
    public InterestResponse acceptInterest(String receiverEmail, Long interestId) {
        Interest interest = getInterestForReceiver(receiverEmail, interestId);

        if (interest.getStatus() != InterestStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only pending interests can be accepted. Current status: " + interest.getStatus());

        interest.setStatus(InterestStatus.ACCEPTED);
        interest.setRespondedAt(LocalDateTime.now());
        Interest saved = interestRepository.save(interest);

        // notify sender
        notificationService.createNotification(
                interest.getSender().getEmail(),
                interest.getReceiver().getName() + " has accepted your interest! 🎉",
                "INTEREST_ACCEPTED"
        );

        // check for mutual match
        interestRepository.findBySenderAndReceiver(interest.getReceiver(), interest.getSender())
                .ifPresent(reverseInterest -> {
                    if (reverseInterest.getStatus() == InterestStatus.ACCEPTED) {
                        notificationService.createNotification(
                                interest.getSender().getEmail(),
                                "🎊 It's a mutual match with " + interest.getReceiver().getName() + "!",
                                "MUTUAL_MATCH"
                        );
                        notificationService.createNotification(
                                interest.getReceiver().getEmail(),
                                "🎊 It's a mutual match with " + interest.getSender().getName() + "!",
                                "MUTUAL_MATCH"
                        );
                    }
                });

        return toResponse(saved);
    }

    @Override
    @Transactional
    public InterestResponse rejectInterest(String receiverEmail, Long interestId) {
        Interest interest = getInterestForReceiver(receiverEmail, interestId);

        if (interest.getStatus() != InterestStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only pending interests can be rejected. Current status: " + interest.getStatus());

        interest.setStatus(InterestStatus.REJECTED);
        interest.setRespondedAt(LocalDateTime.now());
        Interest saved = interestRepository.save(interest);

        // notify sender (soft message)
        notificationService.createNotification(
                interest.getSender().getEmail(),
                interest.getReceiver().getName() + " has reviewed your interest.",
                "INTEREST_REJECTED"
        );

        return toResponse(saved);
    }

    @Override
    @Transactional
    public InterestResponse withdrawInterest(String senderEmail, Long interestId) {
        User sender = getUserByEmail(senderEmail);
        Interest interest = interestRepository.findById(interestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interest not found"));

        if (!interest.getSender().getId().equals(sender.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only withdraw your own interests");

        if (interest.getStatus() != InterestStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only pending interests can be withdrawn. Current status: " + interest.getStatus());

        interest.setStatus(InterestStatus.WITHDRAWN);
        interest.setRespondedAt(LocalDateTime.now());
        return toResponse(interestRepository.save(interest));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterestResponse> getSentInterests(String email, String status) {
        User user = getUserByEmail(email);
        List<Interest> interests = (status == null || status.isBlank())
                ? interestRepository.findBySenderOrderBySentAtDesc(user)
                : interestRepository.findBySenderAndStatusOrderBySentAtDesc(user, parseStatus(status));
        return interests.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterestResponse> getReceivedInterests(String email, String status) {
        User user = getUserByEmail(email);
        List<Interest> interests = (status == null || status.isBlank())
                ? interestRepository.findByReceiverOrderBySentAtDesc(user)
                : interestRepository.findByReceiverAndStatusOrderBySentAtDesc(user, parseStatus(status));
        return interests.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InterestResponse> getMutualMatches(String email) {
        User user = getUserByEmail(email);
        return interestRepository.findMutualMatches(user).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InterestStatsResponse getStats(String email) {
        User user = getUserByEmail(email);
        return InterestStatsResponse.builder()
                .totalSent(interestRepository.countBySender(user))
                .sentPending(interestRepository.countBySenderAndStatus(user, InterestStatus.PENDING))
                .sentAccepted(interestRepository.countBySenderAndStatus(user, InterestStatus.ACCEPTED))
                .sentRejected(interestRepository.countBySenderAndStatus(user, InterestStatus.REJECTED))
                .sentWithdrawn(interestRepository.countBySenderAndStatus(user, InterestStatus.WITHDRAWN))
                .totalReceived(interestRepository.countByReceiver(user))
                .receivedPending(interestRepository.countByReceiverAndStatus(user, InterestStatus.PENDING))
                .receivedAccepted(interestRepository.countByReceiverAndStatus(user, InterestStatus.ACCEPTED))
                .mutualMatches(interestRepository.findMutualMatches(user).size())
                .build();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Interest getInterestForReceiver(String receiverEmail, Long interestId) {
        User receiver = getUserByEmail(receiverEmail);
        Interest interest = interestRepository.findById(interestId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interest not found"));
        if (!interest.getReceiver().getId().equals(receiver.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only respond to interests sent to you");
        return interest;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private Profile getProfileById(Long id) {
        return profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private InterestStatus parseStatus(String status) {
        try {
            return InterestStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Invalid status. Allowed: PENDING, ACCEPTED, REJECTED, WITHDRAWN");
        }
    }

    private InterestResponse toResponse(Interest i) {
        Profile senderProfile = profileRepository.findByUser(i.getSender()).orElse(null);
        Profile receiverProfile = profileRepository.findByUser(i.getReceiver()).orElse(null);

        return InterestResponse.builder()
                .interestId(i.getId())
                .senderProfileId(senderProfile != null ? senderProfile.getId() : null)
                .senderName(i.getSender().getName())
                .senderCity(senderProfile != null ? senderProfile.getCity() : null)
                .senderProfession(senderProfile != null ? senderProfile.getProfession() : null)
                .senderAge(senderProfile != null ? senderProfile.getAge() : null)
                .receiverProfileId(receiverProfile != null ? receiverProfile.getId() : null)
                .receiverName(i.getReceiver().getName())
                .receiverCity(receiverProfile != null ? receiverProfile.getCity() : null)
                .receiverProfession(receiverProfile != null ? receiverProfile.getProfession() : null)
                .receiverAge(receiverProfile != null ? receiverProfile.getAge() : null)
                .status(i.getStatus())
                .message(i.getMessage())
                .sentAt(i.getSentAt())
                .respondedAt(i.getRespondedAt())
                .build();
    }
}
