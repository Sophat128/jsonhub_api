package com.example.jsonhubapi.features.auth;

import com.example.jsonhubapi.email.EmailService;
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
        int otpCode = emailService.verifyCode(myUserRequest);
        myUserRequest.setPassword(passwordEncoder.encode(myUserRequest.getPassword()));
        //insert to app_user
        MyUser myUser = authRepository.insertUser(myUserRequest);
        //insert to user_role
//        String userRole =  authRepository.getUserRoleByUserId(myUser.getUserId());
        //Send Otp to temp_otp table
        LocalDateTime expiredDate = LocalDateTime.now().plusMinutes(2);
        authRepository.sendOtp(otpCode, myUser.getUserId(),expiredDate);

        MyUserDTO myUserDTO = new MyUserDTO();
        myUserDTO.setFullName(myUser.getFullName());
        myUserDTO.setUserId(myUser.getUserId());
        myUserDTO.setMyUserName(myUser.getMyUserName());
        myUserDTO.setEmail(myUser.getUserEmail());
//        myUserDTO.setUserRole(userRole);
        return myUserDTO;
    }

    public UUID getUserId(String equalsUsername) {
        return authRepository.getId(equalsUsername);
    }

    @Override
    public void forgetPassword(String myUsername,String password) {
        authRepository.forgetPassword(myUsername,passwordEncoder.encode(password));
    }

    @Override
    public boolean checkVerify(String email, int otp) {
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
    public List<String> getEmailRepo() {
        return authRepository.getEmailRepo();
    }

    @Override
    public void isVerified(String email) {
        authRepository.isVerify(email);
    }

<<<<<<< HEAD
//    @Override
//    public void insertToken(String token, UUID userId) {
//        UUID findUserId = authRepository.getUserId(userId);
//        if(findUserId == null){
//            authRepository.insertToken(token,userId);
//        }else{
//            authRepository.removeUserId(findUserId);
//            authRepository.insertToken(token,userId);
//        }
//    }
=======
>>>>>>> d9825dd7d3b17ab22487c7af4e74aa8df87c1d14

    public String getUserName(String loginUsername) {
        String username = authRepository.getUserName(loginUsername);
        if (username == null) {
            throw new UsernameNotFoundException("User Not Found");
        }
        return username;


    }
}
