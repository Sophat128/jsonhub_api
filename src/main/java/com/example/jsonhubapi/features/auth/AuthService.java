package com.example.jsonhubapi.features.auth;

import com.example.jsonhubapi.model.request.MyUserRequest;
import com.example.jsonhubapi.model.response.MyUserDTO;
import jakarta.mail.MessagingException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface AuthService extends UserDetailsService {
//    void insertToken(String token, UUID userId);
    MyUserDTO insertUser(MyUserRequest myUserRequest) throws MessagingException;

    String getUserName(String loginUsername);

    UUID getUserId(String equalsUsername);

    void forgetPassword(String myUsername, String password);

    List<String> getEmailRepo();

    void isVerified(String email);

    boolean checkVerify(String email,int otp);

}
