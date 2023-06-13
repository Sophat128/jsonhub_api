package com.example.jsonhubapi.email;

import com.example.jsonhubapi.model.request.MyUserRequest;
import jakarta.mail.MessagingException;

public interface EmailService{
    int verifyCode(MyUserRequest myUserRequest) throws MessagingException;

//    void verifyCodeForgetPassword(String email) throws MessagingException;

    void resendCode(String email) throws MessagingException;

    void invitationUser(String emailByUserID) throws MessagingException;

    void resetPassword(String email) throws MessagingException;
}


