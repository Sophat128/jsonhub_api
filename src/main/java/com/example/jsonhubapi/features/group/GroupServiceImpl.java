package com.example.jsonhubapi.features.group;

import com.example.jsonhubapi.features.controller.ControllerRepository;
import com.example.jsonhubapi.model.response.ResponseProject;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class GroupServiceImpl implements GroupService{

    private final GroupRepository groupRepository;
    private final ControllerRepository controllerRepository;

    public GroupServiceImpl(GroupRepository groupRepository, ControllerRepository controllerRepository) {
        this.groupRepository = groupRepository;
        this.controllerRepository = controllerRepository;
    }

    @Override
    public String getUserEmail(UUID userId) {
        return groupRepository.getEmailByUserID(userId);
    }

    @Override
    public List<String> publicProjects() {
        return groupRepository.publicProjects();
    }

    @Override
    public List<String> privateProjects() {
        UUID currentId = groupRepository.getCurrentId(getUsernameOfCurrentUser());
        return groupRepository.privateProjects(currentId);
    }


    @Override
    public String changePrivacy(Integer projectId, Boolean isPublic) {
        UUID ownerProject = groupRepository.getOwnerId(groupRepository.getProjectNameByProjectId(projectId));
        System.out.println(ownerProject);
        if (currentId().equals(ownerProject)){
            groupRepository.changePrivacy(projectId,isPublic,currentId());
            return "Privacy has changed successfully";
        }else{
            return "You're not the owner.";
        }
    }

    @Override
    public String getToken(String apiKey) {
        String projectName = groupRepository.getProjectNameViaApiKey(apiKey);
        UUID ownerProjectId = groupRepository.getOwnerId(projectName);
        return groupRepository.getToken(ownerProjectId);
    }

    @Override
    public List<String> getGroupProjects() {
        List<Integer> projectIds = groupRepository.getProjectId(currentId());
        List<String> name = new ArrayList<>();
        List<Integer> id;
        for (Integer projectId : projectIds) {
            List<UUID> projectUserIds = groupRepository.getUserId(projectId);
            if (projectUserIds.size() >= 2) {
                id = groupRepository.getGroupProjects();
                for (Integer num : id) {
                    List<String> draftName = groupRepository.getNameProjects(num);
                    name.addAll(draftName);
                }
            }
        }
        return name;
    }

    @Override
    public Boolean isTrue(String apiKey, String projectName) {
        String apiKeyRepo = groupRepository.getApikey(projectName);
        if(apiKeyRepo == null){
            return false;
        }
        return apiKeyRepo.equalsIgnoreCase(apiKey);
    }

    @Override
    public String isFavourite(String projectName) {
        List<String> allProject = controllerRepository.getAllProject(projectName);
        for (String name: allProject) {
            if(projectName.equals(name)){
                int projectId = groupRepository.getProjectIdToFavourite(projectName);
                Integer isExist = groupRepository.isExist(projectId,currentId());
                if(isExist!=null){
                    boolean checkFavourite = groupRepository.checkFavourite(currentId(),projectId);
                    if(checkFavourite){
                        groupRepository.removeFavourite(currentId(),projectId);
                        return projectName+" remove from Favourite.";
                    }else{
                        groupRepository.setFavouriteBack(currentId(),projectId);
                        return "Add "+projectName+" to Favourite Successfully.";
                    }
                }
                groupRepository.isFavourite(currentId(),projectId);
                return "Add "+projectName+" to Favourite Successfully.";
            }
        }
        return projectName + " Doesn't Exist";
    }

    @Override
    public List<String> getAllController() {
        List<String> storeControllerName = new ArrayList<>();
        List<Integer> allProjectOfCurrentUser = groupRepository.getAllProjectIdByCurrentId(currentId());
        for (Integer id : allProjectOfCurrentUser) {
            List<String> allController = groupRepository.getAllController(currentId(),id);
            storeControllerName.addAll(allController);
        }
        return storeControllerName;
    }

    @Override
    public List<String> getPersonalProjects() {
        List<Integer> projectIds = groupRepository.getProjectId(currentId());
        List<String> name = new ArrayList<>();
        List<Integer> id;
        for (Integer projectId : projectIds) {
            List<UUID> projectUserIds = groupRepository.getUserId(projectId);
            if(projectUserIds.size() == 1) {
                id = groupRepository.getPersonProjects();
                for (Integer num : id) {
                    List<String> draftName = groupRepository.getNameProjects(num);
                    name.addAll(draftName);
                }
            }
        }
        return name;
    }

    @Override
    public String addProjectName(String projectName) {
        String randomString = UUID.randomUUID().toString();
        Random random = new Random();
        StringBuilder apiKeyBuilder = new StringBuilder();
        int apiKeyLength = 35;
        for (int i = 0; i < apiKeyLength; i++) {
            int index = random.nextInt(randomString.length());
            apiKeyBuilder.append(randomString.charAt(index));
        }
        String apiKey = apiKeyBuilder.toString();
        List<String> listProjectName = groupRepository.getProjectNameofCurrentUser(currentId());
        for (String s : listProjectName) {
            if (s.equalsIgnoreCase(projectName)) {
                return projectName + " is already Exist";
            }
        }
//        Integer controllerId = groupRepository.getControllerId(currentId());
        groupRepository.addProjectName(projectName,apiKey,currentId());
        return projectName+" Create Successfully";
    }

    @Override
    public String addUserToProject(UUID userId, Integer projectId){
        List<Integer> eachProjectId = groupRepository.getAllProjectId();
        for (Integer integer : eachProjectId) {
            if (Objects.equals(integer, projectId)) {
                String userRoles = groupRepository.getUserRolesInGroup(userId, projectId);
                if (userRoles == null) {
                    groupRepository.addUserToProject(userId, projectId);
                    return "Add Successfully";
                } else {
                    if (userRoles.equalsIgnoreCase("OWNER")) {
                        return "You're Already Owner of Project";
                    } else if (userRoles.equalsIgnoreCase("USER")) {
                        return "You're Already in Project";
                    }
                }
            }
        }
        return "";
    }

    @Override
    public void updateApiKey(String projectName,String newApiKey) {
        UUID currentId = groupRepository.getCurrentId(getUsernameOfCurrentUser());
        groupRepository.updateApiKey(projectName,currentId,newApiKey);
    }

    @Override
    public String deleteProject(String projectName) {
        UUID OwnerProjectId = groupRepository.getOwnerId(projectName);
        List<String> allProject = groupRepository.getAllProject();

        for (String s : allProject) {
            if (s.equalsIgnoreCase(projectName)) {
                if (OwnerProjectId.equals(currentId())) {
                    groupRepository.deleteProject(projectName, currentId());
                    return "Project Delete Successfully";
                } else {
                    return "You're not the owner of projects";

                }
            }
        }
        return projectName+" Does not Exists";
    }

    @Override
    public List<ResponseProject> getAllProjectOfUser() {
        UUID currentId = groupRepository.getCurrentId(getUsernameOfCurrentUser());
        return groupRepository.getAllProjectOfUser(currentId);
    }

    @Override
    public String getProjectIdViaProName(String projectName) {
        return groupRepository.getProjectIdViaProjectName(projectName);
    }

    UUID currentId()  {
        return groupRepository.getCurrentId(getUsernameOfCurrentUser());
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
