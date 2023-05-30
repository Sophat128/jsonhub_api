package com.example.jsonhubapi.features.gmail;

import com.example.jsonhubapi.features.user.MyUser;
import com.example.jsonhubapi.model.response.MyUserDTO;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class GmailServiceImpl implements GmailService{

    private final GmailRepository gmailRepository;
    private final PasswordEncoder passwordEncoder;

    public GmailServiceImpl(GmailRepository gmailRepository, PasswordEncoder passwordEncoder) {
        this.gmailRepository = gmailRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public MyUserDTO insertUser(UserRequestGmail userRequestGmail) {

        MyUser existingUser = gmailRepository.findUserByEmail(userRequestGmail.getEmail());
        if (existingUser != null) {
            MyUser myUser = gmailRepository.updateUser(userRequestGmail);
            String userRole =  gmailRepository.getUserRoleByUserId(myUser.getUserId());
            MyUserDTO myUserDTO = new MyUserDTO();
            myUserDTO.setFullName(myUser.getFullName());
            myUserDTO.setUserId(myUser.getUserId());
            myUserDTO.setMyUserName(myUser.getMyUserName());
            myUserDTO.setEmail(myUser.getUserEmail());
            myUserDTO.setUserRole(userRole);
            return myUserDTO;
        }

        MyUser existingUsername = gmailRepository.findUsernameByEmail(userRequestGmail.getMyUserName());
        if (existingUsername != null) {
            throw new IllegalArgumentException(userRequestGmail.getMyUserName()+" is already taken");
        }

        userRequestGmail.setPassword(passwordEncoder.encode(userRequestGmail.getPassword()));
        //insert to app_user
        MyUser myUser = gmailRepository.insertUser(userRequestGmail);
        //insert to user_role
        String userRole =  gmailRepository.getUserRoleByUserId(myUser.getUserId());

        MyUserDTO myUserDTO = new MyUserDTO();
        myUserDTO.setFullName(myUser.getFullName());
        myUserDTO.setUserId(myUser.getUserId());
        myUserDTO.setMyUserName(myUser.getMyUserName());
        myUserDTO.setEmail(myUser.getUserEmail());
        myUserDTO.setUserRole(userRole);
        return myUserDTO;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        MyUser myUser = gmailRepository.findUserByEmail(email);
        if(myUser == null){
            throw new UsernameNotFoundException("User Not Found");
        }
        return myUser;
    }

    @Override
    public String getUserName(String loginUsername) {
        String username = gmailRepository.getUserName(loginUsername);
        if (username == null) {
            throw new UsernameNotFoundException("User Not Found");
        }
        return username;
    }

    @Override
    public UUID getUserId(String equalsUsername) {
        return gmailRepository.getId(equalsUsername);
    }

    @Override
    public void updateInfoUser(AuthenticationGmailRequest authenticationGmailRequest) {
        if(authenticationGmailRequest.getProfileImage() != null){
            gmailRepository.updateUserInfo(authenticationGmailRequest);
        }
    }

}
