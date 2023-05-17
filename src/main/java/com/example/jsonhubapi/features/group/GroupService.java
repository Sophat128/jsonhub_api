package com.example.jsonhubapi.features.group;

import com.example.jsonhubapi.model.response.ResponseProject;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface GroupService {
    String addProjectName(String projectName);

    String addUserToProject(UUID userId, Integer projectId) throws MessagingException;

    void updateApiKey(String projectName, String newApiKey);

    String deleteProject(String projectName);

    List<ResponseProject> getAllProjectOfUser();

    String getProjectIdViaProName(String projectName);

    String getUserEmail(UUID userId);

    List<String> publicProjects();

    List<String> privateProjects();

    String changePrivacy(Integer projectId, Boolean isPublic);

    String getToken(String apiKey);

    List<String> getPersonalProjects();
    List<String> getGroupProjects();

    Boolean isTrue(String apiKey,String projectName);

    String isFavourite(String projectName);

    List<String> getAllController();
}
