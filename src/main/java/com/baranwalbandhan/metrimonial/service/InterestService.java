package com.baranwalbandhan.metrimonial.service;

import com.baranwalbandhan.metrimonial.dto.response.InterestResponse;
import com.baranwalbandhan.metrimonial.dto.response.InterestStatsResponse;

import java.util.List;

public interface InterestService {

    InterestResponse sendInterest(String senderEmail, Long targetProfileId, String message);

    InterestResponse acceptInterest(String receiverEmail, Long interestId);

    InterestResponse rejectInterest(String receiverEmail, Long interestId);

    InterestResponse withdrawInterest(String senderEmail, Long interestId);

    List<InterestResponse> getSentInterests(String email, String status);

    List<InterestResponse> getReceivedInterests(String email, String status);

    List<InterestResponse> getMutualMatches(String email);

    InterestStatsResponse getStats(String email);
}
