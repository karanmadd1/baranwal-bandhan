package com.baranwalbandhan.metrimonial.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfileSearchResponse {

    private Long id;

    private Integer age;

    private String gender;

    private String city;

    private String state;

    private String profession;

    private String education;

    private String maritalStatus;

    private String height;

    private String caste;

    private String gotra;

    private ProfileImageResponse primaryImage;
}