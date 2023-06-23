package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseProjectCreation {
    private UUID projectId;
    private String apiKey;
}
