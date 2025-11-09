package com.stayease.backend.service;


import java.time.Duration;
import java.util.Optional;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import com.stayease.backend.model.User;
import com.stayease.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OTPRedisService {

    private final StringRedisTemplate redisTemplate;

    // private final NotificationService notificationService;

    private final EmailService emailService;

    private final UserRepository userRepository;

    private final Logger logger = LoggerFactory.getLogger(OTPRedisService.class);

    private static final String OTP_KEY_PREFIX = "OTP:";
    private static final String RATE_LIMIT_PREFIX = "RATE:";
    private static final Duration OTP_EXPIRY = Duration.ofMinutes(5);
    private static final Duration RATE_LIMIT_DURATION = Duration.ofSeconds(60);

    public String generateOTP() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    private void sendOtpToUser(String phone, String otp) {
        // notificationService.sendOtpNotification(phone, otp);
        emailService.sendOtp(phone, otp);
        logger.info("OTP sent to user: {}", phone);
    }

    public String requestOtp(String phone) {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();

        // Rate limiting
        String rateKey = RATE_LIMIT_PREFIX + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateKey))) {
            throw new RuntimeException("Too many requests. Try again after a minute.");
        }

        Optional<User> userOpt = userRepository.findByPhone(phone);
        logger.info("user phone -> {}",phone);
        User user = userOpt.orElseGet(() -> {
            User newUser = new User();
            newUser.setPhone(phone);
            userRepository.save(newUser);
            return newUser;
        });

        // Generate and hash OTP
        String otp = generateOTP();
        String hashedOtp = BCrypt.hashpw(otp, BCrypt.gensalt());

        // Store OTP in Redis with expiry
        String otpKey = OTP_KEY_PREFIX + phone;
        ops.set(otpKey, hashedOtp, OTP_EXPIRY);

        // Set rate limit key
        ops.set(rateKey, "BLOCKED", RATE_LIMIT_DURATION);

        // Send OTP
        sendOtpToUser(phone, otp);

        return otp;
    }

    public boolean verifyOtp(String phone, String inputOtp) {
        ValueOperations<String, String> ops = redisTemplate.opsForValue();
        String otpKey = OTP_KEY_PREFIX + phone;

        String hashedOtp = ops.get(otpKey);
        if (hashedOtp == null) {
            return false; // OTP expired or not found
        }

        // Match input OTP with hashed one
        if (BCrypt.checkpw(inputOtp, hashedOtp)) {
            // OTP correct, delete from Redis
            redisTemplate.delete(otpKey);
            return true;
        }

        return false;
    }

    public void validatePhone(String phone) {
        logger.info("phone -> {}",phone);
        if (phone == null || phone.isEmpty()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty");
        }
//        if (!phone.matches("^\\+\\d{1,3}\\d{10}$")) {
//            throw new IllegalArgumentException("Invalid phone number format. Must start with a country code (e.g., +91) followed by 10 digits.");
//        }
    }
}

