package com.example.jsonhubapi.features.user;

import com.example.jsonhubapi.model.request.MyUserRequest;
import com.example.jsonhubapi.model.response.MyUserDTO;
import com.example.jsonhubapi.model.response.ResponseUserInfo;
import com.example.jsonhubapi.email.EmailService;
import jakarta.mail.MessagingException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final UserRepository userRepository;

    public UserServiceImpl(PasswordEncoder passwordEncoder, EmailService emailService, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        MyUser myUser = userRepository.findUserByEmail(username);
        if(myUser == null){
            throw new UsernameNotFoundException("User Not Found");
        }
        return myUser;
    }

    public MyUserDTO insertUser(MyUserRequest myUserRequest) throws MessagingException {
        //verify Code
        int otpCode = emailService.verifyCode(myUserRequest);

        MyUser existingUser = userRepository.findUserByEmail(myUserRequest.getEmail());
        if (existingUser != null) {
            throw new IllegalArgumentException("Email is already Exist");
        }
        MyUser existingUsername = userRepository.findUsernameByEmail(myUserRequest.getUsername());
        if (existingUsername != null) {
            throw new IllegalArgumentException("Username is already taken");
        }
        myUserRequest.setPassword(passwordEncoder.encode(myUserRequest.getPassword()));
        //insert to app_user
        MyUser myUser = userRepository.insertUser(myUserRequest);
        //insert to user_role
        userRepository.insertRole(myUser.getUserId());
        //Send Otp to temp_otp table
        LocalDateTime expiredDate = LocalDateTime.now().plusMinutes(2);
        userRepository.sendOtp(otpCode, myUser.getUserId(),expiredDate);

        MyUserDTO myUserDTO = new MyUserDTO();
        myUserDTO.setUserId(myUser.getUserId());
        myUserDTO.setUsername(myUser.getUsername());
        myUserDTO.setEmail(myUser.getUserEmail());
        myUserDTO.setUserRole(myUser.getUserRole());
        return myUserDTO;
    }

    public UUID getUserId(String equalsUsername) {
        return userRepository.getId(equalsUsername);
    }

    @Override
    public void forgetPassword(String myUsername,String password) {
        userRepository.forgetPassword(myUsername,passwordEncoder.encode(password));
    }

    @Override
    public List<String> getEmailRepo() {

        return userRepository.getEmailRepo();
    }

    @Override
    public void isVerified(String email) {
        userRepository.isVerify(email);
    }

    @Override
    public List<ResponseUserInfo> getInfo() {
        return userRepository.getInfo();
    }

    @Override
    public ResponseUserInfo getCurrentUser() {
        return userRepository.getCurrentUser(getUsernameOfCurrentUser());
    }

    @Override
    public String updateUserInfo(String fullName, String profileImages, String coverImages) {
        LocalDateTime updated_at = LocalDateTime.now();
        userRepository.updateUserInfo(fullName,profileImages,coverImages,updated_at,getUsernameOfCurrentUser());
        return "Update Successfully";
    }
    @Override
    public String updateUsername(String username) {
        List<String> findUsername = userRepository.findUsername();
        for (String s : findUsername) {
            if (s.equalsIgnoreCase(username)) {
                return "Username already exists";
            }
        }
        userRepository.updateUsername(username,getUsernameOfCurrentUser());
        return "Username Update Successfully";
    }

    @Override
    public boolean checkVerify(String email, int otp) {
        LocalDateTime compareDate = LocalDateTime.now();
        LocalDateTime expiredDate = userRepository.getExpireDate(otp);
        boolean isVerify = expiredDate.isBefore(compareDate);
        if(!isVerify){
            userRepository.isVerify(email);
            return true;
        }else{
            return false;
        }
    }

    String getUsernameOfCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }

    public String getUserName(String loginUsername) {
        String username = userRepository.getUserName(loginUsername);
        if(username == null){
            throw new UsernameNotFoundException("User Not Found");
        }
        return username;
    }

}
