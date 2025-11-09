package com.stayease.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.stayease.backend.model.User;
import com.stayease.backend.repository.UserRepository;

import java.util.Collections;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        log.info("Attempting to load user by identifier: {}", identifier);
        
        // Try to find user by username first
        User user = userRepository.findByUsername(identifier).orElse(null);
        
        // If not found by username, try by email
        if (user == null) {
            log.info("User not found by username, trying by email: {}", identifier);
            user = userRepository.findByEmail(identifier)
                    .orElseThrow(() -> {
                        log.warn("User not found with username or email: {}", identifier);
                        return new UsernameNotFoundException("User not found with username or email: " + identifier);
                    });
        }
        
        log.info("User found: {} (ID: {})", user.getEmail(), user.getUserId());
        
        // Determine the username to use for Spring Security
        // Prefer actual username if available, otherwise use email
        String springSecurityUsername = user.getUsername() != null ? user.getUsername() : user.getEmail();
        
        // Convert user roles to authorities
        var authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

        log.info("Creating UserDetails with username: {} and role: {}", springSecurityUsername, user.getRole());
        
        return new org.springframework.security.core.userdetails.User(
            springSecurityUsername, 
            user.getPassword(),
            authorities
        );
    }
}