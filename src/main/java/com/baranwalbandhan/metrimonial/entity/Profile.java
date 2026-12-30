package com.baranwalbandhan.metrimonial.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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

    @Column(length = 2000)
    private String bio;

    // USER RELATIONSHIP

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProfileImage> images = new ArrayList<>();
}
