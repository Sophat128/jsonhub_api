package com.example.jsonhubapi.features.gmail;

import com.example.jsonhubapi.jwt.JwtTokenUtils;
import com.example.jsonhubapi.model.response.MyUserDTO;
import com.example.jsonhubapi.model.response.ResponseMessages;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@CrossOrigin
@Slf4j
public class GmailController {

    private final GmailService gmailService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtils jwtTokenUtils;

    public GmailController(GmailService gmailService, AuthenticationManager authenticationManager, JwtTokenUtils jwtTokenUtils) {
        this.gmailService = gmailService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtils = jwtTokenUtils;
    }

    //register with gmail
    @PostMapping("/gmail/register")
    @Operation(summary = "register")
    public ResponseEntity<ResponseMessages<MyUserDTO>> register(@Valid @RequestBody UserRequestGmail userRequestGmail) throws MessagingException {

        ResponseMessages<MyUserDTO> responseMessagesObjects = new ResponseMessages<>();
        responseMessagesObjects.setPayload(gmailService.insertUser(userRequestGmail));
        responseMessagesObjects.setDate(LocalDateTime.now());
        responseMessagesObjects.setStatus(true);
        return ResponseEntity.ok().body(responseMessagesObjects);
    }

    @PostMapping("/gmail/login")
    @Operation(summary = "login")
    public ResponseEntity<?> createAuthenticationToken(@Valid @RequestBody AuthenticationGmailRequest authenticationGmailRequest) throws Exception {
        try {
            authenticate(authenticationGmailRequest.getEmail(), authenticationGmailRequest.getPassword());
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Invalid email or password");
        }
        AuthenticationGmailResponse authenticationResponse = new AuthenticationGmailResponse();
        final UserDetails userDetails = gmailService
                .loadUserByUsername(authenticationGmailRequest.getEmail());
        final String token = jwtTokenUtils.generateToken(userDetails);

        String loginUsername = authenticationGmailRequest.getEmail();
        String equalsUsername = gmailService.getUserName(loginUsername);

        if (loginUsername.equals(equalsUsername)) {
            UUID userId = gmailService.getUserId(equalsUsername);
            authenticationResponse.setUserId(userId);
        }

        gmailService.updateInfoUser(authenticationGmailRequest);

        authenticationResponse.setToken(token);
        authenticationResponse.setEmail(authenticationGmailRequest.getEmail());
        authenticationResponse.setProfileImage(authenticationGmailRequest.getProfileImage());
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
