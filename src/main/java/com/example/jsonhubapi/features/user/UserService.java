package com.example.jsonhubapi.features.user;

import com.example.jsonhubapi.model.request.MyUserRequest;
import com.example.jsonhubapi.model.response.MyUserDTO;
import com.example.jsonhubapi.model.response.ResponseUserInfo;
import jakarta.mail.MessagingException;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.UUID;

public interface UserService extends UserDetailsService {
    MyUserDTO insertUser(MyUserRequest myUserRequest) throws MessagingException;

    String getUserName(String loginUsername);

    UUID getUserId(String equalsUsername);

    void forgetPassword(String myUsername, String password);

    List<String> getEmailRepo();

    void isVerified(String email);

    List<ResponseUserInfo> getInfo();

    ResponseUserInfo getCurrentUser();

    String updateUserInfo(String fullName, String profileImages, String coverImages);

    String updateUsername(String username);

    boolean checkVerify(String email,int otp);
}
