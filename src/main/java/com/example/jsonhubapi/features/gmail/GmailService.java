package com.example.jsonhubapi.features.gmail;

import com.example.jsonhubapi.model.response.MyUserDTO;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public interface GmailService {
    MyUserDTO insertUser(UserRequestGmail userRequestGmail);

    UserDetails loadUserByUsername(String email);

    String getUserName(String loginUsername);

    UUID getUserId(String equalsUsername);

    void updateInfoUser(AuthenticationGmailRequest authenticationGmailRequest);

}
