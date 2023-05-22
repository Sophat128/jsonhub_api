package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseUser {
    private String username;
    private String imagePath;
    private String groupRole;
    private String subRole;
}
