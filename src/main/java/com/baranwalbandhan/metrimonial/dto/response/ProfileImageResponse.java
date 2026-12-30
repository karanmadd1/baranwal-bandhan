package com.baranwalbandhan.metrimonial.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileImageResponse {

    private Long id;

    private String imageData;

    private String contentType;

    private boolean primary;
}