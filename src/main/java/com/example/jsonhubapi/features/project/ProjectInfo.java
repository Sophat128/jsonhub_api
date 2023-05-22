package com.example.jsonhubapi.features.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProjectInfo {
    private String projectName;
    private Boolean isPublic;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
