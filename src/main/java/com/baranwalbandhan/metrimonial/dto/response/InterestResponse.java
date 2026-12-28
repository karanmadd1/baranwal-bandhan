package com.baranwalbandhan.metrimonial.dto.response;

import com.baranwalbandhan.metrimonial.constant.InterestStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class InterestResponse {

    private Long interestId;

    // sender info
    private Long senderProfileId;
    private String senderName;
    private String senderCity;
    private String senderProfession;
    private Integer senderAge;

    // receiver info
    private Long receiverProfileId;
    private String receiverName;
    private String receiverCity;
    private String receiverProfession;
    private Integer receiverAge;

    private InterestStatus status;
    private String message;
    private LocalDateTime sentAt;
    private LocalDateTime respondedAt;
}
