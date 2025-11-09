package com.stayease.backend.service;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.stayease.backend.dto.RegisterRequest;
import com.stayease.backend.model.User;
import com.stayease.backend.model.User.Role;
import com.stayease.backend.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User getUserByEmail(String email) {
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            return existingUser.get();
        }
        return null;
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    /**
     * Creates a new user if they don't exist.
     */
    @Transactional
    public Long saveUser(String email, String name, LocalDate lastVisitAt) {
        // check if exists
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setRole(Role.TENANT); // or Enum Role.USER if using enum
        user.setLastVisitAt(lastVisitAt);

        return userRepository.save(user).getUserId();
    }

    /**
     * Overloaded version — accepts a DTO (RegisterRequest)
     */
    @Transactional
    public User createUser(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists");
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setRole(request.getRole());
        user.setPassword(encodedPassword);
        user.setLastVisitAt(LocalDate.now());
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    public void updateLastvisit(String email, LocalDate lastVisitAt) {
        User existingUser = userRepository.findByEmail(email).orElse(null);
        if (existingUser != null) {
            existingUser.setLastVisitAt(lastVisitAt);
            userRepository.save(existingUser);
        }
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}

