package com.example.jsonhubapi.model.response;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MyUserDTO{
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    UUID userId;
    String Email;
    String username;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String userRole = "USER";
}
