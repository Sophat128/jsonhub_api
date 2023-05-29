package com.example.jsonhubapi.features.gmail;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"email","password"})
public class AuthenticationGmailRequest {
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    String email;
    @NotBlank(message = "Password is required")
    String password;
    String profileImage;
}
