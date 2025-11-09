package com.stayease.backend.dto;

import com.stayease.backend.model.User.Role;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String phone;
    private String password;
    private Role role;
}

