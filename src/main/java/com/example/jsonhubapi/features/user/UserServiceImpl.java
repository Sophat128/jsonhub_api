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
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    private final FileStorageProperties fileStorageProperties;
    private final UserRepository userRepository;

    public UserServiceImpl(FileStorageProperties fileStorageProperties, UserRepository userRepository) {
        this.fileStorageProperties = fileStorageProperties;
        this.userRepository = userRepository;
    }

    @Override
    public List<ResponseUserInfo> getInfo() {
        return userRepository.getInfo();
    }


    @Override
    public ResponseInfoProfile getCurrentUser() {
        InfoProfile infoProfile;
        infoProfile = userRepository.getCurrentUser(getUsernameOfCurrentUser());
        ResponseInfoProfile response = new ResponseInfoProfile();

        LocalDateTime now = infoProfile.getCreatedAt();
        YearMonth yearMonth = YearMonth.from(now);

        response.setUserEmail(infoProfile.getUserEmail());
        response.setUserName(infoProfile.getUserName());
        response.setFullName(infoProfile.getFullName());
        response.setProfileImages(infoProfile.getProfileImages());
        response.setCoverImages(infoProfile.getCoverImages());
        response.setCreated_at(yearMonth);
        response.setPersonalProject(getPersonalProjects());
        response.setGroupProject(getGroupProjects());
        return response;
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
                    String coverFile = coverImage.getOriginalFilename();
                    File destCover = new File(directoryPath.toFile(), coverFile);
                    coverImage.transferTo(destCover);

                    userRepository.updateUserInfo(fullName,profileFile,coverFile,updated_at,getUsernameOfCurrentUser());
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
//        userRepository.updateUserInfo(fullName,profileImage,coverImage,updated_at,getUsernameOfCurrentUser());
        return "";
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


    public Integer getPersonalProjects() {
        List<UUID> projectIds = userRepository.getProjectIdById(currentId());

        List<UUID> userId = new ArrayList<>();
        List<UUID> id = new ArrayList<>();

        for (UUID projectId : projectIds) {
            List<UUID> projectUserIds = userRepository.getListUserId(projectId);
            userId.addAll(projectUserIds);
            if(userId.size() == 1) {
                id = userRepository.getPersonProjects();
            }
        }
        return id.size();
    }

    public Integer getGroupProjects() {

        List<UUID> projectIds = userRepository.getProjectIdById(currentId());
        List<UUID> userId = new ArrayList<>();
        List<UUID> id = new ArrayList<>();

        for (UUID projectId : projectIds) {
            List<UUID> projectUserIds = userRepository.getListUserId(projectId);
            userId.addAll(projectUserIds);
            if (userId.size() >= 2) {
                id = userRepository.getGroupProjects();
            }
        }
        return id.size();
    }


    @Override
    public List<String> listUsername() {
        return userRepository.getListUsername();
    }
    UUID currentId()  {
        return userRepository.getCurrentId(getUsernameOfCurrentUser());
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
