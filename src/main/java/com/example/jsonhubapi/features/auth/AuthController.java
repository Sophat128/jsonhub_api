package com.example.jsonhubapi.features.auth;

import com.example.jsonhubapi.email.EmailService;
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
@RequestMapping("/api/v1/auth")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtils jwtTokenUtils;
    private final EmailService emailService;

    public AuthController(AuthService authService, AuthenticationManager authenticationManager, JwtTokenUtils jwtTokenUtils, EmailService emailService) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtils = jwtTokenUtils;
        this.emailService = emailService;
    }

    //Register
    @PostMapping("/register")
    @Operation(summary = "auth-register")
    public ResponseEntity<ResponseMessages<MyUserDTO>> register(@Valid @RequestBody MyUserRequest myUserRequest) throws MessagingException {
        MyUserDTO myUserDTO = authService.insertUser(myUserRequest);
        //getVerifyCode
        ResponseMessages<MyUserDTO> responseMessagesObjects = new ResponseMessages<>();
        responseMessagesObjects.setPayload(myUserDTO);
        responseMessagesObjects.setDate(LocalDateTime.now());
        responseMessagesObjects.setStatus(true);
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    //Code Verify
    @PostMapping("/verification")
    @Operation(summary = "otp verification code")
    public ResponseEntity<ResponseMessages<String>> verifyOTP(@RequestParam String email,@RequestParam String otp) {
        boolean isVerified = authService.checkVerify(email.toLowerCase(),otp);
        ResponseMessages<String> responseMessagesObjects = new ResponseMessages<>();
        if (isVerified) {
            responseMessagesObjects.setPayload("Verification Successfully");
            authService.isVerified(email.toLowerCase());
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
    @Operation(summary = "resend otp verification")
    public ResponseEntity<String> resendCode(@RequestParam String email) {
        try {
            emailService.resendCode(email.toLowerCase());
            return ResponseEntity.ok("Verification code sent successfully!");
        } catch (MessagingException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send verification code.");
        }
    }

    //Input Email(forgetPassword)
    @Operation(summary = "input email for navigate to forget password")
    @PostMapping("/forget-password")
    public Boolean username(@RequestParam String email) throws MessagingException {
        List<String> myEmailRepo = authService.getEmailRepo();
        for(String s : myEmailRepo) {
            if (email.equalsIgnoreCase(s)) {
                emailService.resetPassword(email.toLowerCase());
                return true;
            }
        }
       return false;
    }

    //Changed password
    @PostMapping("/change-password")
    @Operation(summary = "change password")
    public ResponseEntity<ResponseMessages<String>> changePassword(@RequestBody InfoChangePassword password){
        ResponseMessages<String> responseMessagesObjects = new ResponseMessages<>();

        // Validate password
        if (!isValidPassword(password.getNewPassword()) || !isValidPassword(password.getCurrentPassword())) {
            responseMessagesObjects.setPayload("Password must contain at least one digit, one lowercase letter, one uppercase letter, and be at least 8 characters long.");
            responseMessagesObjects.setDate(LocalDateTime.now());
            responseMessagesObjects.setStatus(false);
            return ResponseEntity.badRequest().body(responseMessagesObjects);
        }

        responseMessagesObjects.setPayload(authService.changePassword(password.getCurrentPassword(), password.getNewPassword(), password.getEmail().toLowerCase()));
        responseMessagesObjects.setDate(LocalDateTime.now());
        responseMessagesObjects.setStatus(true);
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    //Forget Password
    @PostMapping("/reset-password")
    @Operation(summary = "reset new password")
    public ResponseEntity<ResponseMessages<String>> forgetPassword(@RequestParam String otpCode,
                                                                   @RequestBody InfoResetPassword resetPassword){
        ResponseMessages<String> responseMessagesObjects = new ResponseMessages<>();
        boolean isVerified = authService.checkVerify(resetPassword.getEmail().toLowerCase(),otpCode);

        if (isVerified) {
            // Validate password
            if (!isValidPassword(resetPassword.getNewPassword())) {
                responseMessagesObjects.setPayload("Password must contain at least one digit, one lowercase letter, one uppercase letter, and be at least 8 characters long.");
                responseMessagesObjects.setDate(LocalDateTime.now());
                responseMessagesObjects.setStatus(false);
                return ResponseEntity.badRequest().body(responseMessagesObjects);
            }

            responseMessagesObjects.setPayload(authService.forgetPassword(resetPassword.getEmail().toLowerCase(), resetPassword.getNewPassword()));
            responseMessagesObjects.setDate(LocalDateTime.now());
            responseMessagesObjects.setStatus(true);
            return ResponseEntity.ok().body(responseMessagesObjects);
        }
        throw new IllegalArgumentException("Verification failed");
    }

    //Login
    @PostMapping("/login")
    @Operation(summary = "auth login")
    public ResponseEntity<?> createAuthenticationToken(@Valid @RequestBody AuthenticationRequest authenticationRequest){

        try {
            authenticate(authenticationRequest.getEmail().toLowerCase(), authenticationRequest.getPassword());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        Boolean isVerified = authService.gotVerified(authenticationRequest.getEmail().toLowerCase());
        if(!isVerified){
            throw new IllegalArgumentException("This account has not been verified.");
        }

        AuthenticationResponse authenticationResponse = new AuthenticationResponse();
        final UserDetails userDetails = authService
                    .loadUserByUsername(authenticationRequest.getEmail().toLowerCase());
        final String token = jwtTokenUtils.generateToken(userDetails);

        String loginUsername = authenticationRequest.getEmail().toLowerCase();
        String equalsUsername = authService.getUserName(loginUsername).toLowerCase();

        if (loginUsername.equals(equalsUsername)) {
            UUID userId = authService.getUserId(equalsUsername);
            authenticationResponse.setUserId(userId);
        }

        authenticationResponse.setToken(token);
        authenticationResponse.setEmail(authenticationRequest.getEmail().toLowerCase());
        ResponseMessages<Object> responseMessagesObjects = new ResponseMessages<>();
        responseMessagesObjects.setDate(LocalDateTime.now());
        responseMessagesObjects.setPayload(authenticationResponse);
        responseMessagesObjects.setStatus(true);
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    private void authenticate(String username, String password) throws Exception {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username.toLowerCase(), password));
        } catch (DisabledException e) {
            throw new Exception("USER_DISABLED", e);
        } catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        }
    }

    private boolean isValidPassword(String password) {
        String passwordPattern = "^(?=.*\\d)(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#$%^&*()\\-_=+{};:,<.>])(?!.*\\s).{8,}$";
        return password.matches(passwordPattern);
    }
}

