package com.stayease.backend.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class AuthResponse {

    private Long id;
    private String token;
    private String email;
    private String username;
    private String uid;

    public AuthResponse(String token) {
        this.token = token;
    }

}
