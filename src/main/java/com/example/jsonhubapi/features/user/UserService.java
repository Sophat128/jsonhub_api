package com.example.jsonhubapi.features.user;

import com.example.jsonhubapi.model.response.ResponseUserInfo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

public interface UserService{

    List<ResponseUserInfo> getInfo();

    ResponseInfoProfile getCurrentUser();

    String updateUserInfo(String fullName, MultipartFile profileImage, MultipartFile coverImage) throws IOException;

    String updateUsername(String username);

    List<String> listUsername();

    ResponseInfoProfile getUserInformation(String username);

    String getUsername(UUID userId);

    UUID getUserId(String username);
}
