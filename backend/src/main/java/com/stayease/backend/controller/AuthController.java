package com.stayease.backend.controller;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.google.firebase.auth.FirebaseToken;
import com.stayease.backend.dto.AuthResponse;
import com.stayease.backend.dto.FcmTokenRequest;
import com.stayease.backend.dto.LoginRequest;
import com.stayease.backend.dto.RegisterRequest;
import com.stayease.backend.model.User;
import com.stayease.backend.model.User.Role;
import com.stayease.backend.service.EmailService;
import com.stayease.backend.service.FcmTokenService;
import com.stayease.backend.service.FirebaseAuthService;
import com.stayease.backend.service.UserService;
import com.stayease.backend.util.JwtUtil;
import com.stayease.backend.util.RateLimiter;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthenticationManager authManager;

    private final FirebaseAuthService firebaseAuthService;

    private final JwtUtil jwtUtil;

    private final UserService userService;

    private final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final RateLimiter resetRateLimiter;

    private final EmailService emailService;

    private final FcmTokenService fcmTokenService;
    
    @PostMapping("/firebase-login")
    /**
     * Handles login with Firebase token.
     *
     * @param authorizationHeader The Authorization header containing the Bearer
     *                            token.
     * @return ResponseEntity with the authentication result.
     */
    public ResponseEntity<?> loginWithFirebase(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestBody FcmTokenRequest loginRequest) {

        try {
            if (!authorizationHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing Bearer token");
            }

            String firebaseToken = authorizationHeader.substring(7);
            FirebaseToken decodedToken = firebaseAuthService.verifyToken(firebaseToken);

            String email = decodedToken.getEmail();
            String uid = decodedToken.getUid();
            String name = decodedToken.getName();

            com.stayease.backend.model.User existingUser = userService.getUserByEmail(email);
            if (existingUser == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User not exists. Please register first.");
            }

            UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                    .username(email)
                    .password("{noop}dummy") // fixed here
                    .roles("TENANT")
                    .build();

            String token = jwtUtil.generateToken(userDetails);

            // Update last visit
            userService.updateLastvisit(email, LocalDate.now());

            // Save or update FCM token
            fcmTokenService.saveUserFcmToken(existingUser, loginRequest.getFcmToken(), loginRequest.getDeviceInfo());

            // Return response
            return ResponseEntity.ok(new AuthResponse(
                    existingUser.getUserId(),
                    token,
                    existingUser.getEmail(),
                    existingUser.getName(),
                    uid));

        } catch (Exception e) {
            logger.error("Firebase login error: ", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid Firebase token: " + e.getMessage());
        }
    }


    @PostMapping("/firebase-signup")
    /**
     * Handles user registration with Firebase token.
     *
     * @param firebaseToken The Firebase token from the Authorization header.
     * @return ResponseEntity with the registration result.
     */
    public ResponseEntity<?> signUpWithFirebase(@RequestHeader("Authorization") String firebaseToken) {
        try {
            FirebaseToken decodedToken = firebaseAuthService.verifyToken(firebaseToken.substring(7));

            String email = decodedToken.getEmail();
            String uid = decodedToken.getUid();
            String name = decodedToken.getName();
            // String phone = decodedToken.getPhoneNumber(); // Get phone if available
            LocalDate lastVisitAt = LocalDate.now();

            User existingUser = userService.getUserByEmail(email);

            if (existingUser != null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User already exists");
            }

            Long id = userService.saveUser(email, name, lastVisitAt);

            UserDetails userDetails = org.springframework.security.core.userdetails.User
                    .withUsername(email)
                    .password("{noop}dummy")
                    .roles("TENANT")
                    .build();
            String jwt = jwtUtil.generateToken(userDetails);

            return ResponseEntity.status(HttpStatus.OK).body(new AuthResponse(id, jwt, email, uid, name));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Firebase token");
        }
    }

    @PostMapping("/password-reset")
    /**
     * Sends a custom password reset email.
     *
     * @param body The request body containing the email address.
     * @return ResponseEntity with the result of the operation.
     */
    public ResponseEntity<?> sendCustomResetEmail(@RequestBody Map<String, String> body) {
        String email = body.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body("Email is required.");
        }

        if (!resetRateLimiter.isAllowed(email)) {
            long wait = resetRateLimiter.secondsUntilNext(email);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Please wait " + wait + " seconds before trying again.");
        }

        try {
            String firebaseResetLink = firebaseAuthService.generatePasswordResetLink(email);

            emailService.sendPasswordResetEmail(email, firebaseResetLink);

            return ResponseEntity.ok("Password reset email sent.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to generate password reset link.");
        }
    }

    @PostMapping("/login")
    /**
     * Handles login for User and admin users.
     *
     * @param request The authentication request containing username and password.
     * @return ResponseEntity with the authentication result.
     */
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {

            logger.info("=== LOGIN ATTEMPT ===");
        logger.info("Login identifier: {}", request.getUsername());
        logger.info("Password length: {}", request.getPassword() != null ? request.getPassword().length() : 0);
            // Authenticate using Spring Security
            Authentication authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()));

            // Extract authenticated principal
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // Check if user is User/admin
            String role = userDetails.getAuthorities().stream()
                    .map(auth -> auth.getAuthority())
                    .findFirst()
                    .orElse("");

            if (!(role.equals("ROLE_ADMIN") || role.equals("ROLE_TENANT"))) {
                return ResponseEntity.status(403).body("Access denied: only User and admin can log in.");
            }

            // Load full User info
            logger.info("Logged in user: {}", userDetails.getUsername());
            User user = userService.getUserByEmail(userDetails.getUsername());

            String token = jwtUtil.generateToken(userDetails);

            // Prepare response
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getUserId() != null ? user.getUserId() : "");
            userInfo.put("name", user.getName() != null ? user.getName() : "");
            userInfo.put("email", user.getEmail() != null ? user.getEmail() : "");
            userInfo.put("username", user.getUsername() != null ? user.getUsername() : "");
            userInfo.put("role", user.getRole() != null ? user.getRole().toString() : "");

            response.put("user", userInfo);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("error -> {}", e);
            return ResponseEntity.status(401).body("Invalid username or password.");
        }
    }

    @PostMapping("/register")
    /**
     * Handles user registration by admin users.
     *
     * @param request The registration request containing user details.
     * @return ResponseEntity with the registration result.
     */
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
        if (Role.ADMIN.equals(request.getRole())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid role");
        }
        userService.createUser(request);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Missing token");
        }

        String token = authHeader.substring(7);
        jwtUtil.blacklistToken(token);
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok("Logged out successfully.");
    }
}