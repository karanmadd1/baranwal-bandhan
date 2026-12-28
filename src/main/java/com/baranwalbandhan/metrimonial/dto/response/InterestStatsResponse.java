package com.baranwalbandhan.metrimonial.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InterestStatsResponse {

    // sent
    private long totalSent;
    private long sentPending;
    private long sentAccepted;
    private long sentRejected;
    private long sentWithdrawn;

    // received
    private long totalReceived;
    private long receivedPending;
    private long receivedAccepted;

    // mutual matches (both accepted each other)
    private long mutualMatches;
}
