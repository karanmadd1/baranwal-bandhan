package com.baranwalbandhan.metrimonial.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponse {


    private Long id;

    // BASIC PERSONAL INFORMATION
    private Integer age;
    private String gender;
    private LocalDate dateOfBirth;
    private String height;
    private Integer weight;
    private String complexion;
    private String bloodGroup;
    private String maritalStatus;
    private String motherTongue;

    // RELIGION AND COMMUNITY
    private String religion;
    private String caste;
    private String subCaste;
    private String gotra;
    private String manglik;

    // EDUCATION AND CAREER
    private String education;
    private String profession;
    private String employmentType;
    private String annualIncome;
    private String workLocation;

    // LOCATION
    private String city;
    private String state;
    private String nativeCity;

    // FAMILY DETAILS
    private String fatherName;
    private String fatherOccupation;
    private String motherName;
    private String motherOccupation;
    private String siblings;
    private String familyType;
    private String familyStatus;

    // ABOUT
    private String bio;

    private List<ProfileImageResponse> images;

    private ProfileImageResponse primaryImage;
}