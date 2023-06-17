package com.example.jsonhubapi.features.project;

import com.example.jsonhubapi.model.response.ResponseProject;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface ProjectService {

    String addUserToManuallyProject(String gmail, UUID projectId, ProjectController.RoleUser roleUser) throws MessagingException;
    String addUserToProject(UUID userId, UUID projectId);

    String updateApiKey(String projectName, String newApiKey);

    String deleteProject(String projectName);

    List<ResponseProject> getAllProjectOfUser();

    UUID getProjectIdViaProName(String projectName);

    String getUserEmail(UUID userId);

    List<String> publicProjects();

    List<String> privateProjects();

    String changePrivacy(UUID projectId, Boolean isPublic, ProjectController.AuthenticationMethod authenticationMethod);

    List<ResponseInfo> getPersonalProjects();
    List<ResponseInfo> getGroupProjects();
    String isFavorite(UUID projectId);

    List<ResponseProjectAndControllerInfo> getAllController();

    ResponseDetailProject listMember(UUID projectId);

    List<ResponseInfo> getInfoProject(String projectName);

    List<ResponseInfo> getFavoriteProject();

    String modifyUserRole(UUID userId, ProjectController.RoleUser roleUser, UUID projectId);

    List<ResponseInfo> getAllInfoProject();

    ResponseProjectCreated addProjectName(String projectName, Boolean isPublic, ProjectController.AuthenticationMethod authenticationMethod);

    List<ResponseInfo> getAllInfoPublicProject();

    String updateProject(UUID projectId,String newProjectName);

    List<EndpointResponse> getListRequestURL(UUID projectId, ProjectController.HttpMethod httpMethod);

    Object accessEndpoint(String route, String apiKey) throws JsonProcessingException;

    List<ResponseInfo> sortMyProjectByName();
    List<ResponseInfo> sortGroupProjectByName();
    List<ResponseInfo> sortGroupProjectByDate();

    List<ResponseInfo> sortMyProjectByDate();

    List<ResponseInfo> sortFavoriteProjectByName();

    List<ResponseInfo> sortFavoriteProjectByDate();

    ResponseProjectCreation getSpecificApikey(UUID projectId);

    String removeMember(UUID projectId, UUID userId);
}