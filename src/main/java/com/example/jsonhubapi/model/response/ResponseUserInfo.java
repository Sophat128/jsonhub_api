package com.example.jsonhubapi.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseUserInfo{
    String fullName;
    String userName;
    String userEmail;
    String profileImages;
    String coverImages;
    LocalDateTime created_at;
}
