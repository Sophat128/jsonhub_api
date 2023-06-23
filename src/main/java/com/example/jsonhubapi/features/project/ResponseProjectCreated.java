package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResponseProjectCreated {
    private UUID projectId;
    private String projectName;
    private String apiKey;
    private Boolean isPublic;
    private String authenticationMethod;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
