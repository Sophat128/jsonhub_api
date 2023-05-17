package com.example.jsonhubapi.model.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"email","password"})
public class MyUserRequest{
//    List<String> roles = Arrays.asList("ROLE_USER", "ROLE_OWNER");

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
//  @Pattern(regexp = "^\\w+([-+.']\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$\n", message = "Email must Valid")
//  @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$\n", message = "Email Must Valid")
    String email;

    @NotBlank(message = "Password is required")
//    @Pattern(regexp = "(?m)^((?=.*\\d)(?=.*[a-z])(?=.*[A-Z]).{8,})$\n", message = "Password must contain at least one digit, one lowercase letter, one uppercase letter, and be at least 8 characters long.")
    String password;
    String username;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String profileImages;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String coverImages;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    String userRole = "USER";
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime created_at = LocalDateTime.now();
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    LocalDateTime updated_at = LocalDateTime.now();
}
