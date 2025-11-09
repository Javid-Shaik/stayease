package com.stayease.backend.dto;

import lombok.Data;

@Data
public class FcmTokenRequest {
    private String fcmToken;
    private Long userId; // user identifier (could be uid or user email)
    private String deviceInfo; // device info string
}
