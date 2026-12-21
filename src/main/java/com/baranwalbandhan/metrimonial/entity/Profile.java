package com.baranwalbandhan.metrimonial.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int age;
    private String profession;
    private String city;
    private String bio;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
}