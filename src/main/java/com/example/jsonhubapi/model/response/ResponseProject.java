package com.example.jsonhubapi.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseProject{
    private String projectName;
    private LocalDateTime createdDate;
    private Boolean isPublic;
    private LocalDateTime updatedDate;
    private String apiKey;
}
