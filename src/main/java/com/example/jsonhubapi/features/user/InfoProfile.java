package com.example.jsonhubapi.features.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor

public class InfoProfile {
    String fullName;
    String userName;
    String userEmail;
    String profileImages;
    String coverImages;
    LocalDateTime createdAt;
}
