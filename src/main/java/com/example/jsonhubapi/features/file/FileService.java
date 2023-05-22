package com.example.jsonhubapi.features.file;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public interface FileService {

    String uploadProfileImage(MultipartFile file) throws IOException;

    ByteArrayResource getFileByFileName(String fileName) throws IOException;

    String uploadCoverImage(MultipartFile file) throws IOException;

    String deleteProfileImages(String fileName);

    String deleteCoverImages(String fileName);
}
