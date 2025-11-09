package com.stayease.backend.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.stayease.backend.dto.FcmTokenRequest;
import com.stayease.backend.model.FcmToken;
import com.stayease.backend.model.User;
import com.stayease.backend.repository.FcmTokenRepository;
import com.stayease.backend.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FcmTokenService {

    private final FcmTokenRepository fcmTokenRepository;
    private final UserRepository userRepository;

    @Transactional
    public void saveUserFcmToken(User user, String token, String deviceInfo) {
        Optional<FcmToken> existing = fcmTokenRepository.findByToken(token);

        FcmToken fcmToken;
        if (existing.isPresent()) {
            fcmToken = existing.get();
            fcmToken.setActive(true);
            fcmToken.setDeviceInfo(deviceInfo);
            fcmToken.setUpdatedAt(LocalDateTime.now());
        } else {
            fcmToken = new FcmToken();
            fcmToken.setToken(token);
            fcmToken.setUser(user);
            fcmToken.setDeviceInfo(deviceInfo);
            fcmToken.setActive(true);
            fcmToken.setCreatedAt(LocalDateTime.now());
            fcmToken.setUpdatedAt(LocalDateTime.now());
        }

        fcmTokenRepository.save(fcmToken);
    }

    public void deactivateToken(String token) {
        fcmTokenRepository.findByToken(token).ifPresent(t -> {
            t.setActive(false);
            t.setUpdatedAt(LocalDateTime.now());
            fcmTokenRepository.save(t);
        });
    }
}
