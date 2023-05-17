package com.example.jsonhubapi.features.auth;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public interface AuthService {
    void insertToken(String token, UUID userId);
}
