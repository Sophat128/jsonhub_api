package com.example.jsonhubapi.features.project;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Projects{
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    int projectId;
    String projectName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    UUID userId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    Boolean isPublic;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime createdDate;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime updatedDate;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String authenticationMethod;
}
