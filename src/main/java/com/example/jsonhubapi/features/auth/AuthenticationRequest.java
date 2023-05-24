package com.example.jsonhubapi.features.auth;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"email","password"})
public class AuthenticationRequest{

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    String email;
    @NotBlank(message = "Password is required")
    @Pattern(regexp = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()\\-_=+{};:,<.>])(?!.*\\s).{8,}$", message = "Password must contain at least one digit, one lowercase letter, one uppercase letter, and be at least 8 characters long.")
    String password;
}
