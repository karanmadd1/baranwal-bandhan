package com.baranwalbandhan.metrimonial.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ContactResponse {

    private Long profileId;
    private String name;

    // masked for free users, real for premium
    private String email;
    private String phone;

    // images: all for premium, empty for free
    private List<String> imageDataList; // Base64 strings

    private boolean isPremiumView;      // true = full data shown
    private long viewsUsed;             // how many unique views used so far
    private long viewsRemaining;        // 100 - viewsUsed
    private long premiumDaysRemaining;  // days left in subscription
    private String message;             // contextual message to show user
}
