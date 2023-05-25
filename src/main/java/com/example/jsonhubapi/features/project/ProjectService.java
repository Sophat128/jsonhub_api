package com.example.jsonhubapi.features.project;

import com.example.jsonhubapi.model.response.ResponseProject;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface ProjectService {
    String addProjectName(String projectName,Boolean isPublic,String authenticationMethod);

    String addUserToProject(UUID userId, UUID projectId) throws MessagingException;

    void updateApiKey(String projectName, String newApiKey);

    String deleteProject(String projectName);

    List<ResponseProject> getAllProjectOfUser();

    List<UUID> getProjectIdViaProName(String projectName);

    String getUserEmail(UUID userId);

    List<String> publicProjects();

    List<String> privateProjects();

    String changePrivacy(UUID projectId, Boolean isPublic,String authenticationMethod);

    List<String> getPersonalProjects();
    List<String> getGroupProjects();

    Boolean isTrue(String apiKey,String projectName);

    String isFavorite(String projectName);

    List<String> getAllController();

    ResponseDetailProject listMember(UUID projectId);

    List<ResponseInfo> getInfoProject(String projectName);

    List<UUID> getFavoriteProject();

    String modifyUserRole(UUID userId, String subRole,UUID projectId);

    List<ResponseInfo> getAllInfoProject(Integer pages, Integer size);
}
