package com.example.jsonhubapi.jwt;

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
public class AuthenticationRequest{
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
//    @Pattern(regexp = "^\\w+([-+.']\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$\n", message = "Email must Valid")
    String email;
    @NotBlank(message = "Password is required")
//    @Pattern(regexp = "(?m)^((?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{8,})$\n", message = "Password must contain at least one digit, one lowercase letter, one uppercase letter, and be at least 8 characters long.")
    String password;
}
