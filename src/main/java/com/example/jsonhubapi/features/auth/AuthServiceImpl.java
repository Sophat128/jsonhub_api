package com.example.jsonhubapi.features.auth;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService{
    private final AuthRepository authRepository;

    public AuthServiceImpl(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    @Override
    public void insertToken(String token, UUID userId) {
        UUID findUserId = authRepository.getUserId(userId);
        System.out.println(findUserId);
        if(findUserId == null){
            authRepository.insertToken(token,userId);
        }else{
            authRepository.removeUserId(findUserId);
            authRepository.insertToken(token,userId);
        }
    }
}
