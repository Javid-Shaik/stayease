package com.stayease.backend.util;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiter {

    private static final long COOLDOWN_MS = 60 * 1000; // 1 minute cooldown
    private final Map<String, Long> lastResetMap = new ConcurrentHashMap<>();

    public boolean isAllowed(String email) {
        long now = Instant.now().toEpochMilli();
        Long last = lastResetMap.get(email);
        if (last == null || now - last >= COOLDOWN_MS) {
            lastResetMap.put(email, now);
            return true;
        }
        return false;
    }

    public long secondsUntilNext(String email) {
        Long last = lastResetMap.get(email);
        if (last == null)
            return 0;
        long elapsed = Instant.now().toEpochMilli() - last;
        return Math.max(0, (COOLDOWN_MS - elapsed) / 1000);
    }
}
