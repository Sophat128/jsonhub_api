package com.example.jsonhubapi.features.user;

import com.example.jsonhubapi.config.FileStorageProperties;
import com.example.jsonhubapi.model.response.ResponseUserInfo;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final FileStorageProperties fileStorageProperties;
    private final UserRepository userRepository;

    public UserServiceImpl(FileStorageProperties fileStorageProperties, UserRepository userRepository) {
        this.fileStorageProperties = fileStorageProperties;
        this.userRepository = userRepository;
    }

//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//
//        MyUser myUser = userRepository.findUserByEmail(username);
//        if(myUser == null){
//            throw new UsernameNotFoundException("User Not Found");
//        }
//        return myUser;
//    }

    @Override
    public List<ResponseUserInfo> getInfo() {
        return userRepository.getInfo();
    }

    @Override
    public ResponseUserInfo getCurrentUser() {
        return userRepository.getCurrentUser(getUsernameOfCurrentUser());
    }

    @Override
    public String updateUserInfo(String fullName, MultipartFile profileImage, MultipartFile coverImage) throws IOException {
        LocalDateTime updated_at = LocalDateTime.now();
        String uploadPath = fileStorageProperties.getUploadPath();

        // Create the target directory if it doesn't exist
        Path directoryPath = Paths.get(uploadPath).toAbsolutePath().normalize();
        File directory = directoryPath.toFile();
        if (!directory.exists()) {
            directory.mkdirs();
        }

        if(fullName != null){
            if(profileImage != null){
                String profileFile = profileImage.getOriginalFilename();
                File dest = new File(directoryPath.toFile(), profileFile);
                profileImage.transferTo(dest);

                if(coverImage != null){
                    userRepository.updateUserInfo(fullName,profileImage,coverImage,updated_at,getUsernameOfCurrentUser());
                    return "Update Successfully";
                }else{
                    userRepository.updateFullNameAndProfileImage(fullName,profileFile,updated_at,getUsernameOfCurrentUser());
                    return "Update FullName and Profile Successfully";
                }
            }else{
                if(coverImage != null){
                    String coverFile = coverImage.getOriginalFilename();
                    File dest1 = new File(directoryPath.toFile(), coverFile);
                    coverImage.transferTo(dest1);
                    userRepository.updateFullNameAndCoverImage(fullName,coverFile,updated_at,getUsernameOfCurrentUser());
                    return "Update FullName and Cover Successfully";
                }else{
                    userRepository.updateFullName(fullName,updated_at,getUsernameOfCurrentUser());
                    return "Update Full Name Successfully";
                }
            }
        }else{

            if(profileImage != null){
                String profileFile = profileImage.getOriginalFilename();
                File dest = new File(directoryPath.toFile(), profileFile);
                profileImage.transferTo(dest);

                if(coverImage != null){
                    String coverFile = coverImage.getOriginalFilename();
                    File dest1 = new File(directoryPath.toFile(), coverFile);
                    coverImage.transferTo(dest1);
                    userRepository.updateProfileAndCoverImage(profileFile,coverFile,updated_at,getUsernameOfCurrentUser());
                    return "Update Profile and Cover Successfully";
                }else{
                    userRepository.updateProfileImages(profileFile,updated_at,getUsernameOfCurrentUser());
                    return "Update Profile Images Successfully";
                }
            }else{
                if(coverImage != null){
                    String coverFile = coverImage.getOriginalFilename();
                    File dest1 = new File(directoryPath.toFile(), coverFile);
                    coverImage.transferTo(dest1);
                    userRepository.updateCoverImage(coverFile,updated_at,getUsernameOfCurrentUser());
                    return "Update Cover Successfully";
                }
            }
        }
        userRepository.updateUserInfo(fullName,profileImage,coverImage,updated_at,getUsernameOfCurrentUser());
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
    public List<String> listUsername() {
        return userRepository.getListUsername();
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
