package com.stayease.backend.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FirebaseConfig {

    private Logger logger = LoggerFactory.getLogger(FirebaseConfig.class);
    private static final String FIREBASE_CONFIG_FILE = "/firebase/smart-queue-system-9f78b-firebase-adminsdk-fbsvc.json";

    @PostConstruct
    public void initialize() {
        try {
            logger.info("Trying to load Firebase config from: {}", FIREBASE_CONFIG_FILE);
            InputStream serviceAccount = getClass()
                    .getResourceAsStream(FIREBASE_CONFIG_FILE);
            if (serviceAccount == null) {
                throw new IllegalStateException("Firebase service account file not found in resources.");
            }

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();

            if (FirebaseApp.getApps().isEmpty()) {
                FirebaseApp.initializeApp(options);
                logger.info("Firebase has been initialized");
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize Firebase", e);
        }
    }
}