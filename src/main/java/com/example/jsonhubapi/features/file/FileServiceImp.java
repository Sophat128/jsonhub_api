package com.example.jsonhubapi.features.file;

import com.example.jsonhubapi.config.FileStorageProperties;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;


@Service
public class FileServiceImp implements FileService {
    private final FileStorageProperties fileStorageProperties;
    private final FileRepository fileRepository;
    public FileServiceImp(FileStorageProperties fileStorageProperties, FileRepository fileRepository) {
        this.fileStorageProperties = fileStorageProperties;
        this.fileRepository = fileRepository;
    }

    // Upload file
    public String uploadProfileImage(MultipartFile file) throws IOException {

        String uploadPath = fileStorageProperties.getUploadPath();

        // Create the target directory if it doesn't exist
        Path directoryPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        File directory = directoryPath.toFile();
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Save the file to the upload directory
        String fileName = file.getOriginalFilename();
        File dest = new File(directoryPath.toFile(), fileName);
        file.transferTo(dest);
        fileRepository.insertProfile(fileName,currentId());
        return fileName;
    }

    // Get file image
    public ByteArrayResource getFileByFileName(String fileName) throws IOException {
        String uploadPath = fileStorageProperties.getUploadPath();

        Path path = Paths.get(uploadPath + fileName);
        // get and response as images
        Resource file = new ByteArrayResource(Files.readAllBytes(path));
        return (ByteArrayResource) file;
    }

    @Override
    public String uploadCoverImage(MultipartFile file) throws IOException {
        String uploadPath = fileStorageProperties.getUploadPath();

        // Create the target directory if it doesn't exist
        Path directoryPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        File directory = directoryPath.toFile();
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Save the file to the upload directory
        String fileName = file.getOriginalFilename();
        File dest = new File(directoryPath.toFile(), fileName);
        file.transferTo(dest);
        fileRepository.insertCover(fileName,currentId());
        return fileName;
    }

    @Override
    public String deleteProfileImages(String fileName) {
        fileRepository.deleteProfileImage(fileName,currentId());
        return "Delete Successfully";
    }

    @Override
    public String deleteCoverImages(String fileName) {
        fileRepository.deleteCoverImage(fileName,currentId());
        return "Delete Successfully";
    }

    UUID currentId(){
        return fileRepository.getCurrentId(getUsernameOfCurrentUser());
    }

    String getUsernameOfCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
}
