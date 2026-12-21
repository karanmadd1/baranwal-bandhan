package com.baranwalbandhan.metrimonial.dto.request;

import lombok.Data;

@Data
public class ProfileRequest {

    private int age;
    private String gender;
    private String profession;
    private String city;
    private String bio;
}