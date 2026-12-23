package com.baranwalbandhan.metrimonial.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Data
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Min(18)
    @Max(60)
    private int age;

    @Column(nullable = false, columnDefinition = "varchar(255) default 'unknown'")
    @NotBlank
    private String gender;

    @NotBlank
    private String profession;
    @NotBlank
    private String city;
    private String bio;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}