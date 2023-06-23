package com.example.jsonhubapi.features.user;

import com.example.jsonhubapi.model.response.ResponseMessages;
import com.example.jsonhubapi.model.response.ResponseUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

//@CrossOrigin(origins = "*", allowedHeaders = "*")
@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    //get-all-user
    @GetMapping("/all-user-info")
    @Operation(summary = "getting all user information")
    public ResponseEntity<List<ResponseUserInfo>> userInfo (){
        List<ResponseUserInfo> info = userService.getInfo();
        return ResponseEntity.ok().body(info);
    }

    //current-user
    @GetMapping("/user-info")
    @Operation(summary = "get current user information")
    public ResponseEntity<ResponseMessages<ResponseInfoProfile>> currentUserInfo(){
        ResponseMessages<ResponseInfoProfile> currentUserInfo = new ResponseMessages<>();
        currentUserInfo.setDate(LocalDateTime.now());
        currentUserInfo.setStatus(true);
        currentUserInfo.setPayload(userService.getCurrentUser());
        return ResponseEntity.ok().body(currentUserInfo);
    }

    //info-user-by-username
    @GetMapping("/user-detail/{username}")
    @Operation(summary = "get user information")
    public ResponseEntity<ResponseMessages<ResponseInfoProfile>> userInfoByUsername(@PathVariable String username){
        ResponseMessages<ResponseInfoProfile> currentUserInfo = new ResponseMessages<>();
        currentUserInfo.setDate(LocalDateTime.now());
        currentUserInfo.setStatus(true);
        currentUserInfo.setPayload(userService.getUserInformation(username));
        return ResponseEntity.ok().body(currentUserInfo);
    }

    //Get username by user_id
    @GetMapping("/username/{userId}")
    @Operation(summary = "get username")
    public ResponseEntity<ResponseMessages<String>> getUserName(@PathVariable UUID userId){
        ResponseMessages<String> currentUserInfo = new ResponseMessages<>();
        currentUserInfo.setDate(LocalDateTime.now());
        currentUserInfo.setStatus(true);
        currentUserInfo.setPayload(userService.getUsername(userId));
        return ResponseEntity.ok().body(currentUserInfo);
    }

    //update info
    @PutMapping(value = "/info-update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @Operation(summary = "update information of current user")
    public ResponseEntity<ResponseMessages<String>> updateInfo(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) MultipartFile profileImage,
            @RequestParam(required = false) MultipartFile coverImage) throws IOException {

        ResponseMessages<String> response = new ResponseMessages<>();

        if (profileImage != null && !isImageFile(profileImage)) {
            response.setPayload("Only JPEG, PNG, and TIFF images are allowed.");
            response.setDate(LocalDateTime.now());
            response.setStatus(false);
            return ResponseEntity.badRequest().body(response);
        }

        if (coverImage != null && !isImageFile(coverImage)) {
            response.setPayload("Only JPEG, PNG, and TIFF images are allowed.");
            response.setDate(LocalDateTime.now());
            response.setStatus(false);
            return ResponseEntity.badRequest().body(response);
        }

        response.setPayload(userService.updateUserInfo(fullName, profileImage, coverImage));
        response.setDate(LocalDateTime.now());
        response.setStatus(true);
        return ResponseEntity.ok().body(response);
    }

    //update username
    @PutMapping("/username")
    @Operation(summary = "change username")
    public ResponseEntity<ResponseMessages<String>> updateUsername(@RequestParam String username){
        ResponseMessages<String> response = new ResponseMessages<>();
        response.setPayload(userService.updateUsername(username));
        response.setDate(LocalDateTime.now());
        response.setStatus(true);
        return ResponseEntity.ok().body(response);
    }

    //Get UserId by username
    @GetMapping("/user-id/{username}")
    @Operation(summary = "get userid by username")
    public ResponseEntity<ResponseMessages<UUID>> userId(@PathVariable String username){
        ResponseMessages<UUID> responses = new ResponseMessages<>();
        responses.setDate(LocalDateTime.now());
        responses.setStatus(true);
        responses.setPayload(userService.getUserId(username));
        return ResponseEntity.ok().body(responses);
    }

    //Get all username
//    @GetMapping("/list-username")
//    @Operation(summary = "get-all-username")
//    public ResponseEntity<ResponseMessages<List<String>>> listUsername(){
//        ResponseMessages<List<String>> response = new ResponseMessages<>();
//        response.setPayload(userService.listUsername());
//        response.setDate(LocalDateTime.now());
//        response.setStatus(true);
//        return ResponseEntity.ok().body(response);
//    }

    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType != null) {
            return contentType.equals("image/jpeg") ||
                    contentType.equals("image/png") ||
                    contentType.equals("image/tiff");
        }
        return false;
    }
}
