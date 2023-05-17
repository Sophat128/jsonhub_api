package com.example.jsonhubapi.features.auth;

import com.example.jsonhubapi.email.EmailService;
import com.example.jsonhubapi.features.user.UserService;
import com.example.jsonhubapi.jwt.AuthenticationRequest;
import com.example.jsonhubapi.jwt.AuthenticationResponse;
import com.example.jsonhubapi.jwt.JwtTokenUtils;
import com.example.jsonhubapi.model.request.MyUserRequest;
import com.example.jsonhubapi.model.response.MyUserDTO;
import com.example.jsonhubapi.model.response.ResponseMessages;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtils jwtTokenUtils;
    private final EmailService emailService;
    String myUsername;

    public AuthController(UserService userService, AuthService authService, AuthenticationManager authenticationManager, JwtTokenUtils jwtTokenUtils, EmailService emailService) {
        this.userService = userService;
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtils = jwtTokenUtils;
        this.emailService = emailService;
    }

    //Register
    @PostMapping("/register")
    @Operation(summary = "register")
    public ResponseEntity<ResponseMessages<Object>> register(@Valid @RequestBody MyUserRequest myUserRequest) throws MessagingException {
        MyUserDTO myUserDTO = userService.insertUser(myUserRequest);
        //getVerifyCode
        ResponseMessages<Object> responseMessagesObjects = new ResponseMessages<>();
        responseMessagesObjects.setPayload(myUserDTO);
        responseMessagesObjects.setDate(LocalDateTime.now());
        responseMessagesObjects.setStatus(true);
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    //Code Verify
    @PostMapping("/verification")
    @Operation(summary = "Verify-Code OTP")
    public ResponseEntity<ResponseMessages<Object>> verifyOTP(@RequestParam String email,@RequestParam int otp) {
        boolean isVerified = userService.checkVerify(email,otp);
        ResponseMessages<Object> responseMessagesObjects = new ResponseMessages<>();
        if (isVerified) {
            responseMessagesObjects.setPayload("Verification Successfully");
            userService.isVerified(email);
            responseMessagesObjects.setStatus(true);
        } else {
            responseMessagesObjects.setPayload("Verification failed");
            responseMessagesObjects.setStatus(false);
        }
        responseMessagesObjects.setDate(LocalDateTime.now());
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    //resendCode
    @PostMapping("/resend-code")
    @Operation(summary = "Resend-Code by Email")
    public ResponseEntity<String> resendCode(@RequestParam String email) {
        try {
            emailService.resendCode(email);
            return ResponseEntity.ok("Verification code sent successfully!");
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send verification code.");
        }
    }

    //Input Email(forgetPassword)
    @Operation(summary = "Input Email for Navigator to Reset Password")
    @PostMapping("/forget-password")
    public Boolean username(@RequestParam String email) throws MessagingException {
        List<String> myEmailRepo = userService.getEmailRepo();
        for(String s : myEmailRepo) {
            if (email.equalsIgnoreCase(s)) {
                emailService.resendCode(email);
                return true;
            }
        }
       return false;
    }

    //Forget Password
    @PostMapping("/reset-password")
    @Operation(summary = "Reset-Password")
    public ResponseEntity<ResponseMessages<Object>> forgetPassword(@RequestParam String forgetPassword){
        ResponseMessages<Object> responseMessagesObjects = new ResponseMessages<>();
        userService.forgetPassword(myUsername,forgetPassword);
        responseMessagesObjects.setPayload("Password Changed Successful");
        responseMessagesObjects.setDate(LocalDateTime.now());
        responseMessagesObjects.setStatus(true);
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    //Login
    @PostMapping("/login")
    @Operation(summary = "login")
    public ResponseEntity<?> createAuthenticationToken(@Valid @RequestBody AuthenticationRequest authenticationRequest) throws Exception {

        try {
            authenticate(authenticationRequest.getEmail(), authenticationRequest.getPassword());
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid email or password");
        }

        AuthenticationResponse authenticationResponse = new AuthenticationResponse();
        final UserDetails userDetails = userService
                .loadUserByUsername(authenticationRequest.getEmail());
        final String token = jwtTokenUtils.generateToken(userDetails);

        String loginUsername = authenticationRequest.getEmail();
        String equalsUsername = userService.getUserName(loginUsername);

        if (loginUsername.equals(equalsUsername)) {
            UUID userId = userService.getUserId(equalsUsername);
            authenticationResponse.setUserId(userId);
        }
        authService.insertToken(token, userService.getUserId(equalsUsername));
        authenticationResponse.setToken(token);
        authenticationResponse.setEmail(authenticationRequest.getEmail());
        ResponseMessages<Object> responseMessagesObjects = new ResponseMessages<>();
        responseMessagesObjects.setDate(LocalDateTime.now());
        responseMessagesObjects.setPayload(authenticationResponse);
        responseMessagesObjects.setStatus(true);
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    private void authenticate(String username, String password) throws Exception {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (DisabledException e) {
            throw new Exception("USER_DISABLED", e);
        } catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        }
    }
}

