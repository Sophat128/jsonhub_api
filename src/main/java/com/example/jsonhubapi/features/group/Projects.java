package com.example.jsonhubapi.features.group;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Projects {
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    int projectId;
    String projectName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    UUID userId;
}
