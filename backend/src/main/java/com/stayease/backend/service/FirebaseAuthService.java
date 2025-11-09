package com.stayease.backend.service;

import org.springframework.stereotype.Service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;

@Service
public class FirebaseAuthService {

    public FirebaseToken verifyToken(String firebaseToken) throws Exception {
        return FirebaseAuth.getInstance().verifyIdToken(firebaseToken);
    }

    public String generatePasswordResetLink(String email) {
        try {
            return FirebaseAuth.getInstance().generatePasswordResetLink(email);
        } catch (FirebaseAuthException e) {
            e.printStackTrace();
        }
        return "";
    }
}
