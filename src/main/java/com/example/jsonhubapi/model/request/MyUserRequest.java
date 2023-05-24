package com.example.jsonhubapi.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"fullName ","email","password"})
public class MyUserRequest{
    String fullName;
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
//  @Pattern(regexp = "^(?!.*\\.\\.)[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$\n", message = "Email Must Valid")
    String email;

    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()\\-_=+{};:,<.>])(?!.*\\s).{8,}$", message = "Password must contain at least one digit, one lowercase letter, one uppercase letter, and be at least 8 characters long.")
    String password;

    String myUserName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String profileImages;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String coverImages;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String userRole;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime createdAt = LocalDateTime.now();
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime updatedAt = LocalDateTime.now();

}
