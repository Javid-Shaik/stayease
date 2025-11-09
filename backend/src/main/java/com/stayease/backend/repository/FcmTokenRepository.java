package com.stayease.backend.repository;

import com.stayease.backend.model.FcmToken;
import com.stayease.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FcmTokenRepository extends JpaRepository<FcmToken, Long> {
    List<FcmToken> findByUser(User user);
    void deleteByToken(String fcmToken);
    Optional<FcmToken> findByToken(String token);
}
