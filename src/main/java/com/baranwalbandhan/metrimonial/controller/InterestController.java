package com.baranwalbandhan.metrimonial.controller;

import com.baranwalbandhan.metrimonial.dto.response.InterestResponse;
import com.baranwalbandhan.metrimonial.dto.response.InterestStatsResponse;
import com.baranwalbandhan.metrimonial.service.InterestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interests")
@RequiredArgsConstructor
public class InterestController {

    private final InterestService interestService;

    // send interest to a profile
    @PostMapping("/send/{profileId}")
    public ResponseEntity<InterestResponse> sendInterest(
            @PathVariable Long profileId,
            @RequestParam(required = false) String message,
            Authentication authentication
    ) {
        return ResponseEntity.ok(interestService.sendInterest(authentication.getName(), profileId, message));
    }

    // accept a received interest
    @PutMapping("/{interestId}/accept")
    public ResponseEntity<InterestResponse> acceptInterest(
            @PathVariable Long interestId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(interestService.acceptInterest(authentication.getName(), interestId));
    }

    // reject a received interest
    @PutMapping("/{interestId}/reject")
    public ResponseEntity<InterestResponse> rejectInterest(
            @PathVariable Long interestId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(interestService.rejectInterest(authentication.getName(), interestId));
    }

    // withdraw a sent interest (only if still PENDING)
    @PutMapping("/{interestId}/withdraw")
    public ResponseEntity<InterestResponse> withdrawInterest(
            @PathVariable Long interestId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(interestService.withdrawInterest(authentication.getName(), interestId));
    }

    // get all interests sent by me, optional filter by status
    @GetMapping("/sent")
    public ResponseEntity<List<InterestResponse>> getSentInterests(
            @RequestParam(required = false) String status,
            Authentication authentication
    ) {
        return ResponseEntity.ok(interestService.getSentInterests(authentication.getName(), status));
    }

    // get all interests received by me, optional filter by status
    @GetMapping("/received")
    public ResponseEntity<List<InterestResponse>> getReceivedInterests(
            @RequestParam(required = false) String status,
            Authentication authentication
    ) {
        return ResponseEntity.ok(interestService.getReceivedInterests(authentication.getName(), status));
    }

    // get mutual matches (both accepted each other)
    @GetMapping("/matches")
    public ResponseEntity<List<InterestResponse>> getMutualMatches(Authentication authentication) {
        return ResponseEntity.ok(interestService.getMutualMatches(authentication.getName()));
    }

    // get full stats summary
    @GetMapping("/stats")
    public ResponseEntity<InterestStatsResponse> getStats(Authentication authentication) {
        return ResponseEntity.ok(interestService.getStats(authentication.getName()));
    }
}
