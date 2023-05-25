package com.example.jsonhubapi.features.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.YearMonth;

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ResponseInfoProfile {
    String fullName;
    String userName;
    String userEmail;
    String profileImages;
    String coverImages;
    YearMonth created_at;
    Integer personalProject;
    Integer groupProject;
}
