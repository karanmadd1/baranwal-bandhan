package com.baranwalbandhan.metrimonial.dto.response;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserResponse {

    private Long id;

    private String name;

    private String email;

    private String phone;

    private String role;

    private boolean active;

    private boolean premium;
}