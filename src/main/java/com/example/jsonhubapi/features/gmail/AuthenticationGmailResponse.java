package com.example.jsonhubapi.features.gmail;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticationGmailResponse {
    UUID userId;
    String email;
    String profileImage;
    String token;
}
