package com.example.jsonhubapi.features.auth;

import com.example.jsonhubapi.email.EmailService;
import com.example.jsonhubapi.exception.NotFoundExceptionClass;
import com.example.jsonhubapi.features.user.MyUser;
import com.example.jsonhubapi.model.request.MyUserRequest;
import com.example.jsonhubapi.model.response.MyUserDTO;
import jakarta.mail.MessagingException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService{

    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;


    public AuthServiceImpl(PasswordEncoder passwordEncoder, EmailService emailService, AuthRepository authRepository) {
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.authRepository = authRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MyUser myUser = authRepository.findUserByEmail(username);
        if(myUser == null){
            throw new UsernameNotFoundException("User Not Found");
        }
        return myUser;
    }

    public MyUserDTO insertUser(MyUserRequest myUserRequest) throws MessagingException {

        MyUser existingUser = authRepository.findUserByEmail(myUserRequest.getEmail());
        if (existingUser != null) {
            throw new IllegalArgumentException("Email is already Exist");
        }

        MyUser existingUsername = authRepository.findUsernameByEmail(myUserRequest.getMyUserName());
        if (existingUsername != null) {
            throw new IllegalArgumentException(myUserRequest.getMyUserName()+" is already taken");
        }
        //verify Code
        String otpCode = String.valueOf(emailService.verifyCode(myUserRequest));
        myUserRequest.setPassword(passwordEncoder.encode(myUserRequest.getPassword()));
        //insert to app_user
        MyUser myUser = authRepository.insertUser(myUserRequest);
        //insert to user_role
        String userRole =  authRepository.getUserRoleByUserId(myUser.getUserId());
        //Send Otp to temp_otp table
        LocalDateTime expiredDate = LocalDateTime.now().plusMinutes(2);
        authRepository.sendOtp(otpCode, myUser.getUserId(),expiredDate);

        MyUserDTO myUserDTO = new MyUserDTO();
        myUserDTO.setFullName(myUser.getFullName());
        myUserDTO.setUserId(myUser.getUserId());
        myUserDTO.setMyUserName(myUser.getMyUserName());
        myUserDTO.setEmail(myUser.getUserEmail());
        myUserDTO.setUserRole(userRole);
        return myUserDTO;
    }

    public UUID getUserId(String equalsUsername) {
        return authRepository.getId(equalsUsername);
    }

    @Override
    public String forgetPassword(String myUsername,String password) {
        List<String> email = authRepository.getEmail();
        for (String s : email) {
            if (s.equalsIgnoreCase(myUsername)) {
                authRepository.forgetPassword(myUsername, passwordEncoder.encode(password));
                return "Password changed successfully.";
            }
        }
        throw new NotFoundExceptionClass(myUsername+ " is not exist.");
    }

    @Override
    public boolean checkVerify(String email, String otp) {
        LocalDateTime compareDate = LocalDateTime.now();
        LocalDateTime expiredDate = authRepository.getExpireDate(otp);
        if(expiredDate!= null){
            boolean isVerify = expiredDate.isBefore(compareDate);
            if(!isVerify){
                authRepository.isVerify(email);
                return true;
            }else{
                return false;
            }
        }else{
            return false;
        }
    }

    @Override
    public String changePassword(String currentPassword, String newPassword, String email) {

        String checkPassword = authRepository.getCurrentPassword(email.toLowerCase());
        boolean isCorrect = passwordEncoder.matches(currentPassword,checkPassword);
            if (isCorrect) {
                authRepository.changePassword(passwordEncoder.encode(newPassword), email.toLowerCase());
                return "Password changed successfully.";
            }
        throw new IllegalArgumentException("Current Password isn't correct. Please Try Again.");
    }

    @Override
    public Boolean gotVerified(String email) {
        return authRepository.gotVerified(email);
    }

    @Override
    public List<String> getEmailRepo() {
        return authRepository.getEmailRepo();
    }

    @Override
    public void isVerified(String email) {
        authRepository.isVerify(email);
    }


    public String getUserName(String loginUsername) {
        String username = authRepository.getUserName(loginUsername);
        if (username == null) {
            throw new UsernameNotFoundException("User Not Found");
        }
        return username;

    }
}
