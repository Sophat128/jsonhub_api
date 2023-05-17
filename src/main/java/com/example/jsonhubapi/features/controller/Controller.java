package com.example.jsonhubapi.features.controller;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Controller {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    int controllerId;
    String controllerName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime createdDate = LocalDateTime.now();
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime updatedDate = LocalDateTime.now();
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    UUID userId;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    Integer projectId;
}
