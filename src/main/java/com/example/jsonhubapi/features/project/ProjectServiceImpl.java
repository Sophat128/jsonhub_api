package com.example.jsonhubapi.features.project;

import com.example.jsonhubapi.features.controller.ControllerRepository;
import com.example.jsonhubapi.model.response.ResponseProject;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ControllerRepository controllerRepository;


    String randomString;
    Random random = new Random();
    StringBuilder apiKeyBuilder = new StringBuilder();


    public ProjectServiceImpl(ProjectRepository projectRepository, ControllerRepository controllerRepository) {
        this.projectRepository = projectRepository;
        this.controllerRepository = controllerRepository;
    }

    @Override
    public String getUserEmail(UUID userId) {
        return projectRepository.getEmailByUserID(userId);
    }

    @Override
    public List<String> publicProjects() {
        return projectRepository.publicProjects();
    }

    @Override
    public List<String> privateProjects() {
        List<UUID> projectId = projectRepository.getProjectId(currentId(),"OWNER");
        List<String> response = new ArrayList<>();
        for (UUID id : projectId){
            List<String> projectName = projectRepository.getPrivateProject(id,false);
            response.addAll(projectName);
        }
        return response;
    }


    @Override
    public String changePrivacy(UUID projectId, Boolean isPublic,String authenticationMethod) {
        UUID ownerProject = projectRepository.getOwnerIdOfProject(projectId,"OWNER");
        if (currentId().equals(ownerProject)){
            if(isPublic){
                projectRepository.updateProject(projectId);
                return "Privacy has changed successfully";
            }else{
                randomString = UUID.randomUUID().toString();
                int apiKeyLength = 35;
                for (int i = 0; i < apiKeyLength; i++) {
                    int index = random.nextInt(randomString.length());
                    apiKeyBuilder.append(randomString.charAt(index));
                }
                String apiKey = apiKeyBuilder.toString();

                if(authenticationMethod.equalsIgnoreCase("token")){
                    projectRepository.updateProjectToPrivateWithToken(projectId,authenticationMethod);
                    return "Privacy has changed successfully";
                }else if (authenticationMethod.equalsIgnoreCase("apikey")){
                    projectRepository.updateProjectToPrivateWithApiKey(projectId,authenticationMethod,apiKey);
                    return "Privacy has changed successfully";
                }else{
                    return "Authentication not in the scope (token,apikey)";
                }
            }
        }else{
            return "You're not the owner.";
        }
    }

    @Override
    public List<String> getGroupProjects() {
        List<UUID> projectIds = projectRepository.getProjectIdById(currentId());
        List<String> name = new ArrayList<>();
        List<UUID> id;
        for (UUID projectId : projectIds) {
            List<UUID> projectUserIds = projectRepository.getUserId(projectId);
            if (projectUserIds.size() >= 2) {
                id = projectRepository.getGroupProjects();
                for (UUID num : id) {
                    List<String> draftName = projectRepository.getNameProjects(num);
                    name.addAll(draftName);
                }
            }
        }
        return name;
    }

    @Override
    public Boolean isTrue(String apiKey, String projectName) {
        String apiKeyRepo = projectRepository.getApikey(projectName);
        if(apiKeyRepo == null){
            return false;
        }
        return apiKeyRepo.equalsIgnoreCase(apiKey);
    }

    @Override
    public String isFavorite(String projectName) {
        List<String> allProject = controllerRepository.getAllProject(projectName);
        for (String name: allProject) {
            if(projectName.equals(name)){
                UUID projectId = projectRepository.getProjectIdToFavourite(projectName);
                UUID isExist = projectRepository.isExist(projectId,currentId());
                List<UUID> findProjectId = projectRepository.getProjectIdByProjectName(projectName);
                for (UUID id : findProjectId) {
                    if(id.equals(isExist)){
                        projectRepository.removeFavorite(currentId(),isExist);
                        return "remove "+projectName+" from favorite successfully.";
                    }
                }
                projectRepository.isFavorite(currentId(),projectId);
                return "Add "+projectName+" to Favourite Successfully.";
            }
        }
        return projectName + " Doesn't Exist";
    }

    @Override
    public List<String> getAllController() {
        List<String> storeControllerName = new ArrayList<>();
        List<UUID> allProjectOfCurrentUser = projectRepository.getAllProjectIdByCurrentId(currentId());
        for (UUID id : allProjectOfCurrentUser) {
            List<String> allController = projectRepository.getAllController(currentId(),id);
            storeControllerName.addAll(allController);
        }
        return storeControllerName;
    }

    @Override
    public ResponseDetailProject listMember(UUID projectId) {

        ProjectInfo getInfoProject = projectRepository.getSpecificProjectInfo(projectId);
        List<UUID> countController = projectRepository.getControllerFromProjectId(projectId);
        List<UUID> getCountEndPoint = projectRepository.getAllEndpointOfEachController(projectId);

        for (UUID id : countController) {
            List<UUID> countEndPoint = projectRepository.getAllEndpointOfEachController(id);
            getCountEndPoint.addAll(countEndPoint);
        }

        List<UUID> memberID = projectRepository.getMemberId(projectId);
        List<ResponseUser> responseUserData = new ArrayList<>();
        HashMap<UUID,ResponseUser> getUserData = new HashMap<>();

        for (UUID uuid : memberID) {
            List<ResponseUser> data = projectRepository.getDataUser(uuid,projectId);
            responseUserData.addAll(data);
        }

        IntStream.range(0, responseUserData.size()).forEach(i -> {
            HashMap<UUID, ResponseUser> userData = new HashMap<>();
            userData.put(memberID.get(i), responseUserData.get(i));
            getUserData.putAll(userData);
        });

        ResponseDetailProject responseDetailProject = new ResponseDetailProject();
        responseDetailProject.setCountMember(projectRepository.getMemberId(projectId).size());
        responseDetailProject.setProjectInfo(getInfoProject);
        responseDetailProject.setCountController(projectRepository.getControllerFromProjectId(projectId).size());
        responseDetailProject.setUserData(getUserData);
        responseDetailProject.setCountEndPoint(getCountEndPoint.size());

        return responseDetailProject;
    }

    @Override
    public List<ResponseInfo> getInfoProject(String projectName) {
        List<UUID> projectId = projectRepository.getProjectIdByProjectName(projectName);

        List<UUID> responseCountURL = new ArrayList<>();

        HashMap<UUID, Integer> responseCountEndpointURL = new HashMap<>();
        List<UUID> ResponseControllerId =  new ArrayList<>();

        for(UUID value : projectId) {
            List<UUID> controllerId = projectRepository.getControllerFromProjectId(value);
            ResponseControllerId.addAll(controllerId);
            HashMap<UUID, Integer> returnCountEndpointURL = new HashMap<>();

            if (ResponseControllerId.size() != 0) {
                for (UUID uuid : ResponseControllerId) {
                    List<UUID> countEndpoint = projectRepository.getAllEndpointOfEachController(uuid);
                    responseCountURL.addAll(countEndpoint);
                    returnCountEndpointURL.put(value, responseCountURL.size());
                    responseCountEndpointURL.putAll(returnCountEndpointURL);
                }
            } else {
                returnCountEndpointURL.put(value, 0);
                responseCountEndpointURL.putAll(returnCountEndpointURL);
            }
        }

        List<UUID> listUserId = new ArrayList<>();
        List<ProjectInfo> projectInfos = new ArrayList<>();
        List<ResponseUser> responseUserInfo = new ArrayList<>();

        //get info project
        IntStream.range(0, projectId.size()).forEach(i -> {
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), "OWNER");
            listUserId.addAll(listUserIdOfProject);
            List<ProjectInfo> projectInfo = projectRepository.getProjectInfo(projectId.get(i));
            projectInfos.addAll(projectInfo);
            List<ResponseUser> userInfo = projectRepository.getDataUser(listUserId.get(i), projectId.get(i));
            responseUserInfo.addAll(userInfo);
        });


        Map<UUID, MergedObject> setAll = new HashMap<>();
        Map<UUID, MergedObject> responseAllInfo = new HashMap<>();
        List<MergedObject> mergedList = new ArrayList<>();

        IntStream.range(0, projectId.size()).forEach(i -> {
            MergedObject mergedObject = new MergedObject();
            ResponseProjectInfo responseProjectInfo = new ResponseProjectInfo();
            responseProjectInfo.setUrlEndpoint(responseCountEndpointURL.get(projectId.get(i)));
            responseProjectInfo.setProjectInfo(projectInfos.get(i));
            mergedObject.setProjectInfo(responseProjectInfo);
            mergedObject.setUserInfo(responseUserInfo.get(i));
            mergedList.add(mergedObject);
        });

        IntStream.range(0, projectId.size()).forEach(i -> {
            setAll.put(projectId.get(i), mergedList.get(i));
            responseAllInfo.putAll(setAll);
        });

        List<ResponseInfo> responses = new ArrayList<>();
        IntStream.range(0, responseAllInfo.size()).forEach(i -> {
            ResponseInfo responseInfo = new ResponseInfo();
            responseInfo.setProjectId(projectId.get(i));
            responseInfo.setInfo(responseAllInfo.get(projectId.get(i)));
            responses.add(responseInfo);
        });

        return responses;
    }

    @Override
    public List<UUID> getFavoriteProject() {
        return projectRepository.getFavoriteProject(currentId());
    }

    @Override
    public String modifyUserRole(UUID userId, String subRole,UUID projectId) {
        UUID ownerId = projectRepository.getOwnerIdOfProject(projectId,"OWNER");
        if(currentId().equals(ownerId)){
            if(subRole.equals("EDITOR") || subRole.equals("VIEW_ONLY")){
                projectRepository.modifyUserRole(userId,subRole,projectId);
                return "Change User Role Successfully..";
            }else{
                return "SubRole aren't in the scope of (EDITOR,VIEWER_ONLY)";
            }
        }
        return "Only Owner project can Edit.";
    }

    @Override
    public List<ResponseInfo> getAllInfoProject(Integer pages, Integer size) {

        List<UUID> projectId = projectRepository.getAllProjectIdForInfo(false,pages,size);

        List<UUID> responseCountURL = new ArrayList<>();

        HashMap<UUID, Integer> responseCountEndpointURL = new HashMap<>();
        List<UUID> ResponseControllerId =  new ArrayList<>();

        for(UUID value : projectId) {
            List<UUID> controllerId = projectRepository.getControllerFromProjectId(value);
            ResponseControllerId.addAll(controllerId);

            HashMap<UUID, Integer> returnCountEndpointURL = new HashMap<>();
            if (ResponseControllerId.size() != 0) {
                for (UUID uuid : ResponseControllerId) {
                    List<UUID> countEndpoint = projectRepository.getAllEndpointOfEachController(uuid);
                    responseCountURL.addAll(countEndpoint);
                    returnCountEndpointURL.put(value, responseCountURL.size());
                    responseCountEndpointURL.putAll(returnCountEndpointURL);
                }
            } else {
                returnCountEndpointURL.put(value, 0);
                responseCountEndpointURL.putAll(returnCountEndpointURL);
            }
        }

        List<UUID> listUserId = new ArrayList<>();
        List<ProjectInfo> projectInfos = new ArrayList<>();
        List<ResponseUser> responseUserInfo = new ArrayList<>();

        //get info project
        IntStream.range(0, projectId.size()).forEach(i -> {
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), "OWNER");
            listUserId.addAll(listUserIdOfProject);
            List<ProjectInfo> projectInfo = projectRepository.getProjectInfo(projectId.get(i));
            projectInfos.addAll(projectInfo);
            List<ResponseUser> userInfo = projectRepository.getDataUser(listUserId.get(i), projectId.get(i));
            responseUserInfo.addAll(userInfo);
        });

        Map<UUID, MergedObject> setAll = new HashMap<>();
        Map<UUID, MergedObject> responseAllInfo = new HashMap<>();

        List<MergedObject> mergedList = new ArrayList<>();

        List<MergedObject> responseMergedList = new ArrayList<>();

        List<ResponseProjectInfo> projectInfoList = new ArrayList<>();
        List<ResponseProjectInfo> responseProjectInfoList = new ArrayList<>();

        for (int i = 0; i < projectId.size(); i++) {
            ResponseProjectInfo responseProjectInfo = new ResponseProjectInfo();

            responseProjectInfo.setUrlEndpoint(responseCountEndpointURL.get(projectId.get(i)));
            responseProjectInfo.setProjectInfo(projectInfos.get(i));
            projectInfoList.add(responseProjectInfo);
            responseProjectInfoList.addAll(projectInfoList);

        }
        for (int i = 0; i < projectId.size(); i++) {
            MergedObject mergedObject = new MergedObject();
            System.out.println("i: "+ i + ": " + projectInfoList.get(i) );
            mergedObject.setProjectInfo(projectInfoList.get(i));

            mergedObject.setUserInfo(responseUserInfo.get(i));
            mergedList.add(mergedObject);
            responseMergedList.addAll(mergedList);
        }
        for (int i = 0; i < projectId.size(); i++) {
            setAll.put(projectId.get(i), mergedList.get(i));
            responseAllInfo.putAll(setAll);
        }

        List<ResponseInfo> responses = new ArrayList<>();
        IntStream.range(0, projectId.size()).forEach(i -> {
            ResponseInfo responseInfo = new ResponseInfo();
            responseInfo.setProjectId(projectId.get(i));
            responseInfo.setInfo(responseAllInfo.get(projectId.get(i)));
            responses.add(responseInfo);
        });

        return responses;
    }

    @Override
    public List<String> getPersonalProjects() {
        List<UUID> projectIds = projectRepository.getProjectIdById(currentId());
        List<UUID> userId = new ArrayList<>();

        List<String> name = new ArrayList<>();
        List<UUID> id;

        for (UUID projectId : projectIds) {
            List<UUID> projectUserIds = projectRepository.getUserId(projectId);
            userId.addAll(projectUserIds);
            if(userId.size() == 1) {
                id = projectRepository.getPersonProjects();
                for (UUID num : id) {
                    List<String> draftName = projectRepository.getNameProjects(num);
                    name.addAll(draftName);
                }
            }
        }
        return name;
    }

    @Override
    public String addProjectName(String projectName,Boolean isPublic,String authenticationMethod) {
        String randomString = UUID.randomUUID().toString();
        Random random = new Random();
        String apiKeyBuilder;
        int apiKeyLength = 35;
        apiKeyBuilder = IntStream.range(0, apiKeyLength).map(i -> random.nextInt(randomString.length())).mapToObj(index -> String.valueOf(randomString.charAt(index))).collect(Collectors.joining());
        String apiKey = apiKeyBuilder;
        List<UUID> getProjectId = projectRepository.getProjectIdByOwner(currentId(), "OWNER");
        List<String> responses = new ArrayList<>();
        for (UUID id :getProjectId) {
            List<String> listProjectName = projectRepository.getProjectNameofCurrentUser(id);
            responses.addAll(listProjectName);
        }
        for (String s : responses) {
            if (s.equalsIgnoreCase(projectName)) {
                return projectName + " is already Exist";
            }
        }

        UUID projectId = UUID.randomUUID();
        if(isPublic) {
            projectRepository.addProjectName(projectId,projectName, isPublic, LocalDateTime.now(), LocalDateTime.now());
            projectRepository.insertIntoProjectUser(currentId(),projectId,"OWNER",null);
            return projectName + " Create Successfully";
        }else{
            if(authenticationMethod == null){
                return "Please insert authentication method";
            }else if(authenticationMethod.equalsIgnoreCase("token")){
                projectRepository.addProjectNameWithToken(projectId,projectName, isPublic,authenticationMethod,LocalDateTime.now(), LocalDateTime.now());
                projectRepository.insertIntoProjectUser(currentId(),projectId,"OWNER",null);
                return projectName + " Create Successfully";
            }else if(authenticationMethod.equalsIgnoreCase("apikey")){
                projectRepository.addProjectNameWithApiKey(projectId,projectName, isPublic, authenticationMethod, apiKey,LocalDateTime.now(), LocalDateTime.now());
                projectRepository.insertIntoProjectUser(currentId(),projectId,"OWNER",null);
                return projectName + " Create Successfully";
            }else{
                return "Authentication Method Doesn't in the scope";
            }
        }
    }

    @Override
    public String addUserToProject(UUID userId, UUID projectId){
        List<UUID> eachProjectId = projectRepository.getAllProjectId();
        for (UUID integer : eachProjectId) {
            if (Objects.equals(integer, projectId)) {
                String userRoles = projectRepository.getUserRolesInGroup(userId, projectId);
                if (userRoles == null) {
                    projectRepository.addUserToProject(userId, projectId);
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
        UUID currentId = projectRepository.getCurrentId(getUsernameOfCurrentUser());
        projectRepository.updateApiKey(projectName,currentId,newApiKey);
    }

    @Override
    public String deleteProject(String projectName) {

        List<UUID> projectId = projectRepository.getProjectIdViaProjectName(projectName);
        List<UUID> userOwner = new ArrayList<>();
        for (UUID id :projectId) {
            List<UUID> ownerProjectId = projectRepository.getOwnerId(id,"OWNER");
            userOwner.addAll(ownerProjectId);
        }

        List<String> allProject = projectRepository.getAllProject();
        System.out.println("All Project: "+allProject);
        for (String s : allProject) {
            if (s.equalsIgnoreCase(projectName)) {
                for (UUID owner: userOwner) {
                    if (owner.equals(currentId())) {
                        projectRepository.deleteProject(projectName);
                        return "Project Delete Successfully";
                    }
                }
                return "You're not the owner of projects";
            }
        }
        return projectName+" Does not Exists";
    }

    public List<ResponseProject> getAllProjectOfUser() {
        List<UUID> projectId = projectRepository.getProjectIdById(currentId());
        List<ResponseProject> response = new ArrayList<>();

        for (UUID id : projectId) {
            List<ResponseProject> getProject = projectRepository.getAllProjectOfUser(id);
            response.addAll(getProject);
        }
        return response;
    }


    @Override
    public List<UUID> getProjectIdViaProName(String projectName) {
        return projectRepository.getProjectIdViaProjectName(projectName);
    }

    UUID currentId()  {
        return projectRepository.getCurrentId(getUsernameOfCurrentUser());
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
