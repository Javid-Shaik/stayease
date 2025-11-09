package com.stayease.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.stayease.backend.service.OTPRedisService;

@RestController
@RequestMapping("/api/user")
public class OTPController {

    @Autowired
    private OTPRedisService otpService;

    // Endpoint to request OTP
    @GetMapping("/request-otp")
    public ResponseEntity<String> requestOtp(@RequestParam String phone) {
        try {
            otpService.validatePhone(phone);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid phone number: " + e.getMessage());
        }
        try {
            String otp = otpService.requestOtp(phone);
            return ResponseEntity.ok("OTP sent to phone " + phone + ": " + otp);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error requesting OTP: " + e);
        }
    }

    // Endpoint to verify OTP
    @GetMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(@RequestParam String phone, @RequestParam String otp) {
        boolean isVerified = otpService.verifyOtp(phone, otp);

        if (isVerified) {
            return ResponseEntity.ok("OTP verified successfully.");
        }

        return ResponseEntity.status(400).body("Invalid OTP or OTP expired.");
    }
}
