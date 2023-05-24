package com.example.jsonhubapi.features.user;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MyUser implements UserDetails{

    String fullName;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    UUID userId;
    String myUserName;
    String userEmail;
    String userPassword;
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    List<String> userRole = new ArrayList<>();
    String profileImages;
    String coverImages;
    LocalDateTime createdAt = LocalDateTime.now();
    LocalDateTime updatedAt;


    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        for (String role : userRole) {
            authorities.add(new SimpleGrantedAuthority(role.toUpperCase()));
        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return userPassword;
    }
    @Override
    public String getUsername() {
        return userEmail;
    }
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    @Override
    public boolean isEnabled() {
        return true;
    }
}
