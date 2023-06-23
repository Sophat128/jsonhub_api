package com.example.jsonhubapi.features.project;

import com.example.jsonhubapi.enumeration.AuthenticationMethod;
import com.example.jsonhubapi.enumeration.Role;
import com.example.jsonhubapi.enumeration.SubRole;
import com.example.jsonhubapi.exception.NotFoundExceptionClass;
import com.example.jsonhubapi.features.controller.ControllerRepository;
import com.example.jsonhubapi.model.response.ResponseProject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.Authentication;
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
    public List<String> publicProjects() {
        return projectRepository.publicProjects();
    }
    @Override
    public List<String> privateProjects() {
        List<UUID> projectId = projectRepository.getProjectId(currentId(),String.valueOf(Role.OWNER));
        List<String> response = new ArrayList<>();
        for (UUID id : projectId){
            List<String> projectName = projectRepository.getPrivateProject(id,false);
            response.addAll(projectName);
        }
        return response;
    }

    @Override
    public String changePrivacy(UUID projectId, Boolean isPublic, ProjectController.AuthenticationMethod authenticationMethod) {
        UUID ownerProject = projectRepository.getOwnerIdOfProject(projectId,String.valueOf(Role.OWNER));
        List<UUID> getAllProject = projectRepository.getAllProjectIds(currentId());
        if(!getAllProject.contains(projectId)){
            throw new IllegalArgumentException("This project is not exists in your repository.");
        }
        if (currentId().equals(ownerProject)){
            if(isPublic){
                projectRepository.updateProject(projectId);
                return "Privacy has changed successfully";
            }else{
                String checkAuthenticationMethod = projectRepository.getAuthenticationMethod(projectId);
                if(authenticationMethod == null) {
                    throw new IllegalArgumentException("Please insert AuthenticationMethod.");
                }else{
                    if(checkAuthenticationMethod.equalsIgnoreCase(authenticationMethod.name())){
                        throw new IllegalArgumentException("This private project is already "+ authenticationMethod.name());
                    }
                    randomString = UUID.randomUUID().toString();
                    int apiKeyLength = 18;
                    for (int i = 0; i < apiKeyLength; i++) {
                        int index = random.nextInt(randomString.length());
                        apiKeyBuilder.append(randomString.charAt(index));
                    }
                    String apiKey = apiKeyBuilder.toString();

                    if(authenticationMethod.name().equalsIgnoreCase(String.valueOf(AuthenticationMethod.TOKEN))){
                        projectRepository.updateProjectToPrivateWithToken(projectId,authenticationMethod.name());
                        return "Privacy has changed successfully";
                    }else if (authenticationMethod.name().equalsIgnoreCase(String.valueOf(AuthenticationMethod.APIKEY))){
                        projectRepository.updateProjectToPrivateWithApiKey(projectId,authenticationMethod.name(),apiKey);
                        return "Privacy has changed successfully";
                    }else{
                        return "Authentication method not supported. Please use either 'TOKEN' or 'APIKEY'.";
                    }
                }
            }
        }else{
            return "You're not the owner.";
        }
    }

    @Override
    public List<ResponseInfo> getGroupProjects() {
        List<UUID> projectIds = projectRepository.getGroupProjectIdById(currentId());
        List<UUID> projectUserIds;
        List<UUID> response = new ArrayList<>();
        for (UUID projectId : projectIds) {
            projectUserIds = projectRepository.getListUserId(projectId);
            if (projectUserIds.size() >= 2) {
                response.add(projectId);
            }
        }
        List<String> projectName;
        List<String> allProjectName = new ArrayList<>();

        for (UUID projectId : response) {
            projectName = projectRepository.getNameProjects(projectId);
            allProjectName.addAll(projectName);
        }

        List<UUID> projectId = new ArrayList<>();
        for (String s : allProjectName) {
            List<UUID> getProjectId = projectRepository.getProjectIdByProjectName(s);
            projectId.addAll(getProjectId);
        }

        HashMap<UUID, Integer> responseCountEndpointURL = new HashMap<>();

        List<UUID> countEndpoint;
        for (UUID uuid : projectId) {
            int sizeURL = 0;
            List<UUID> controllerId = projectRepository.getControllerFromProjectId(uuid);
            for (UUID value : controllerId) {
                countEndpoint = projectRepository.getAllEndpointOfEachController(value);
                sizeURL += countEndpoint.size();
            }
            responseCountEndpointURL.put(uuid, sizeURL);
        }

        List<UUID> listUserId = new ArrayList<>();
        List<ProjectInfo> projectInfos = new ArrayList<>();
        List<ResponseUser> responseUserInfo = new ArrayList<>();

        //get info project
        IntStream.range(0, projectId.size()).forEach(i -> {
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), String.valueOf(Role.OWNER));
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
    public String isFavorite(UUID projectId) {
        Boolean isPublic = projectRepository.getPrivacy(projectId);
        UUID ownerId = projectRepository.getOwnerIdOfProject(projectId, "OWNER");
        String projectName = controllerRepository.getProjectName(projectId);
        List<String> allProject = controllerRepository.getAllProject(projectId);

        if(!String.valueOf(ownerId).equalsIgnoreCase(String.valueOf(currentId()))) {
            if (isPublic) {
                for (String name : allProject) {
                    if (projectName.equals(name)) {
                        UUID getProjectId = projectRepository.getProjectIdToFavourite(projectName);
                        UUID isExist = projectRepository.isExist(getProjectId, currentId());
                        List<UUID> findProjectId = projectRepository.getProjectIdByProjectName(projectName);
                        for (UUID id : findProjectId) {
                            if (id.equals(isExist)) {
                                projectRepository.removeFavorite(currentId(), isExist);
                                return "remove " + projectName + " from favorite successfully.";
                            }
                        }
                        projectRepository.isFavorite(currentId(), projectId);
                        return "Add " + projectName + " to favourite successfully.";
                    }
                }
                return projectName + " Doesn't Exist";
            }
            throw new IllegalArgumentException("This project is not public.");
        }
        for (String name : allProject) {
            if (projectName.equals(name)) {
                UUID getProjectId = projectRepository.getProjectIdToFavourite(projectName);
                UUID isExist = projectRepository.isExist(getProjectId, currentId());
                List<UUID> findProjectId = projectRepository.getProjectIdByProjectName(projectName);
                for (UUID id : findProjectId) {
                    if (id.equals(isExist)) {
                        projectRepository.removeFavorite(currentId(), isExist);
                        return "remove " + projectName + " from favorite successfully.";
                    }
                }
                projectRepository.isFavorite(currentId(), projectId);
                return "Add " + projectName + " to favourite successfully.";
            }
        }
        return projectName + " Doesn't Exist";
    }

    @Override
    public List<ResponseProjectAndControllerInfo> getAllController() {

        HashMap<String,List<UUID>> responseControllerOfProject = new HashMap<>();
        List<UUID> allProjectOfCurrentUser = projectRepository.getAllProjectIdByCurrentId(currentId());
        List<String> responseProjectName = new ArrayList<>();

        for (UUID id : allProjectOfCurrentUser) {
            List<UUID> allController = projectRepository.getAllController(currentId(), id);
            List<String> projectName = projectRepository.getNameProjects(id);
            responseProjectName.addAll(projectName);
            responseControllerOfProject.put(String.valueOf(id), allController);
        }

        List<ResponseProjectAndControllerInfo> responseProjectAndControllerInfo = new ArrayList<>();
        for (int i = 0; i < allProjectOfCurrentUser.size(); i++) {

            ResponseProjectAndControllerInfo info = new ResponseProjectAndControllerInfo();
            info.setProjectName(responseProjectName.get(i));
            List<ResponseControllerInfo> responseAll = new ArrayList<>();

            for (int j = 0; j < responseControllerOfProject.get(String.valueOf(allProjectOfCurrentUser.get(i))).size(); j++) {
                List<String> controllerName = projectRepository.getControllerName(responseControllerOfProject.get(String.valueOf(allProjectOfCurrentUser.get(i))).get(j));

                List<UUID> countUrl = projectRepository.getCountUrlOfEachController(responseControllerOfProject.get(String.valueOf(allProjectOfCurrentUser.get(i))).get(j));
                for (String s : controllerName) {
                    List<ResponseControllerInfo> response = new ArrayList<>();
                    ResponseControllerInfo responseControllerInfo = new ResponseControllerInfo();
                    responseControllerInfo.setControllerName(s);
                    responseControllerInfo.setUrlEndpoint(countUrl.size());
                    response.add(responseControllerInfo);
                    responseAll.addAll(response);
                }

            }
            info.setCountController(responseControllerOfProject.get(String.valueOf(allProjectOfCurrentUser.get(i))).size());
            info.setControllerInfo(responseAll);
            responseProjectAndControllerInfo.add(info);

        }
        return responseProjectAndControllerInfo;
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

        for (UUID uuid : memberID) {
            List<ResponseUser> data = projectRepository.getDataUser(uuid,projectId);
            responseUserData.addAll(data);
        }

        ResponseDetailProject responseDetailProject = new ResponseDetailProject();
        responseDetailProject.setCountMember(projectRepository.getMemberId(projectId).size());
        responseDetailProject.setProjectInfo(getInfoProject);
        responseDetailProject.setCountController(projectRepository.getControllerFromProjectId(projectId).size());
        responseDetailProject.setUserData(responseUserData);
        responseDetailProject.setCountEndPoint(getCountEndPoint.size());

        return responseDetailProject;
    }

    @Override
    public List<ResponseInfo> getInfoProject(String projectName) {
        List<UUID> projectId = projectRepository.getProjectIdByProjectNameAndCurrentId(projectName,currentId());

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
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), String.valueOf(Role.OWNER));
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
    public List<ResponseInfo> getFavoriteProject() {



        List<UUID> projectID = projectRepository.getFavoriteProject(currentId());
        List<String> responseProjectName = new ArrayList<>();
        for (UUID item : projectID) {
            List<String> projectName = projectRepository.getNameProjects(item);
            responseProjectName.addAll(projectName);
        }
        List<UUID> projectId = new ArrayList<>();
        for (String s : responseProjectName) {
            List<UUID> getProjectId = projectRepository.getProjectIdByProjectName(s);
            projectId.addAll(getProjectId);
        }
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
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), String.valueOf(Role.OWNER));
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
    public String modifyUserRole(UUID userId, ProjectController.RoleUser roleUser, UUID projectId) {
        UUID ownerId = projectRepository.getOwnerIdOfProject(projectId,String.valueOf(Role.OWNER));
        List<UUID> allProjectId = projectRepository.getAllProjectIdByUserId(currentId());
        List<UUID> memberId = projectRepository.getMemberId(projectId);
        if(!allProjectId.contains(projectId)){
            throw new NotFoundExceptionClass("This project has not been found in your repository.");
        }
        if(!memberId.contains(userId)){
          throw new NotFoundExceptionClass("This user is not in the project.");
        }
        String checkRole = projectRepository.getSubRole(userId,projectId);
        if(currentId().equals(ownerId)){
            if(roleUser.name().equals(String.valueOf(SubRole.EDITOR)) || roleUser.name().equals(String.valueOf(SubRole.VIEWER))){
                if(checkRole.equalsIgnoreCase(roleUser.name())){
                    throw new IllegalArgumentException("This user is already " + roleUser.name());
                }
                projectRepository.modifyUserRole(userId,roleUser.name(),projectId);
                return "Changed user role successfully.";
            }else{
                throw new IllegalArgumentException("SubRole aren't in the scope of (EDITOR,VIEWER)");
            }
        }
        throw new IllegalArgumentException("Warning: allow only owner project.");
    }

    @Override
    public List<ResponseInfo> getAllInfoProject() {
        List<UUID> projectId = projectRepository.getAllProjectIdForInfo(currentId());
        HashMap<UUID, Integer> responseCountEndpointURL = new HashMap<>();
        List<UUID> ResponseControllerId = new ArrayList<>();
        HashMap<UUID, Integer> returnCountEndpointURL;
        for (UUID value : projectId) {
            List<UUID> controllerId = projectRepository.getControllerFromProjectId(value);
            ResponseControllerId.addAll(controllerId);
            returnCountEndpointURL = new HashMap<>();
            if (ResponseControllerId.size() > 0) {
                for (UUID uuid : ResponseControllerId) {
                    List<UUID> countEndpoint = projectRepository.getAllEndpointOfEachController(uuid);
                    returnCountEndpointURL.put(value, countEndpoint.size());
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
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), String.valueOf(Role.OWNER));
            listUserId.addAll(listUserIdOfProject);
            List<ProjectInfo> projectInfo = projectRepository.getProjectInfo(projectId.get(i));
            projectInfos.addAll(projectInfo);
            List<ResponseUser> userInfo = projectRepository.getDataUser(listUserId.get(i), projectId.get(i));
            responseUserInfo.addAll(userInfo);
        });

        Map<UUID, MergedObject> setAll = new HashMap<>();
        Map<UUID, MergedObject> responseAllInfo = new HashMap<>();

        List<MergedObject> mergedList = new ArrayList<>();
        List<ResponseProjectInfo> projectInfoList = new ArrayList<>();

        IntStream.range(0, projectId.size()).forEach(i -> {
            ResponseProjectInfo responseProjectInfo = new ResponseProjectInfo();
            responseProjectInfo.setUrlEndpoint(responseCountEndpointURL.get(projectId.get(i)));
            responseProjectInfo.setProjectInfo(projectInfos.get(i));
            projectInfoList.add(responseProjectInfo);
        });
        IntStream.range(0, projectId.size()).forEach(i -> {
            MergedObject mergedObject = new MergedObject();
            mergedObject.setProjectInfo(projectInfoList.get(i));
            mergedObject.setUserInfo(responseUserInfo.get(i));
            mergedList.add(mergedObject);
        });
        IntStream.range(0, projectId.size()).forEach(i -> {
            setAll.put(projectId.get(i), mergedList.get(i));
            responseAllInfo.putAll(setAll);
        });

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
    public List<ResponseInfo> getPersonalProjects() {

        List<UUID> projectIds = projectRepository.getProjectIdById(currentId());
        Map<UUID,List<UUID>> userId = new HashMap<>();
        HashMap<UUID,List<UUID>> responseUserId = new HashMap<>();
        List<String> name = new ArrayList<>();
        for (UUID projectId : projectIds) {
            userId.put(projectId, projectRepository.getUserId(projectId));
            responseUserId.putAll(userId);
        }
        List<UUID> id = new ArrayList<>();
        for (int i = 0; i < responseUserId.size(); i++) {
            if (responseUserId.get(projectIds.get(i)).size() <= 1) {
                id.add(projectIds.get(i));
            }
        }
        for (UUID num : id) {
            List<String> draftName = projectRepository.getNameProjects(num);
            name.addAll(draftName);
        }
        List<UUID> projectId = new ArrayList<>();

        for (String s : name) {
            List<UUID> getProjectId = projectRepository.getProjectIdByProjectName(s);
            projectId.addAll(getProjectId);
        }
        HashMap<UUID, Integer> returnCountEndpointURL = new HashMap<>();

        List<UUID> listUserId = new ArrayList<>();
        List<ProjectInfo> projectInfos = new ArrayList<>();
        List<ResponseUser> responseUserInfo = new ArrayList<>();

        //get info project
        IntStream.range(0, projectId.size()).forEach(i -> {
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), String.valueOf(Role.OWNER));
            listUserId.addAll(listUserIdOfProject);
            List<ProjectInfo> projectInfo = projectRepository.getProjectInfo(projectId.get(i));
            projectInfos.addAll(projectInfo);
            List<ResponseUser> userInfo = projectRepository.getDataUser(listUserId.get(i), projectId.get(i));
            responseUserInfo.addAll(userInfo);
        });

        Map<UUID, MergedObject> setAll = new HashMap<>();
        Map<UUID, MergedObject> responseAllInfo = new HashMap<>();
        List<MergedObject> mergedList = new ArrayList<>();
        List<UUID> countEndpoint;

        for (UUID uuid : projectId) {
            int sizeURL = 0;
            List<UUID> controllerId = projectRepository.getControllerFromProjectId(uuid);
            for (UUID value : controllerId) {
                countEndpoint = projectRepository.getAllEndpointOfEachController(value);
                sizeURL += countEndpoint.size();
            }
            returnCountEndpointURL.put(uuid, sizeURL);
        }

        IntStream.range(0, projectId.size()).forEach(i -> {
            MergedObject mergedObject = new MergedObject();
            ResponseProjectInfo responseProjectInfo = new ResponseProjectInfo();
            responseProjectInfo.setUrlEndpoint(returnCountEndpointURL.get(projectId.get(i)));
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
    public ResponseProjectCreated addProjectName(String projectName, Boolean isPublic, ProjectController.AuthenticationMethod authenticationMethod) {
        ResponseProjectCreated response;
        String strWithoutSpaces = projectName.replaceAll("\\s+", "");
        String randomString = UUID.randomUUID().toString();
        Random random = new Random();
        String apiKeyBuilder;
        int apiKeyLength = 35;
        apiKeyBuilder = IntStream.range(0, apiKeyLength).map(i -> random.nextInt(randomString.length())).mapToObj(index -> String.valueOf(randomString.charAt(index))).collect(Collectors.joining());
        String apiKey = apiKeyBuilder;
        List<UUID> getProjectId = projectRepository.getProjectIdByOwner(currentId(), String.valueOf(Role.OWNER));
        List<String> responses = new ArrayList<>();
        for (UUID id :getProjectId) {
            List<String> listProjectName = projectRepository.getProjectNameofCurrentUser(id);
            responses.addAll(listProjectName);
        }
        for (String s : responses) {
            if (s.equalsIgnoreCase(strWithoutSpaces)) {
                throw new IllegalArgumentException(strWithoutSpaces + " is already exist.");
            }
        }

        UUID projectId = UUID.randomUUID();
        if(isPublic) {
            response =  projectRepository.addProjectName(projectId,strWithoutSpaces, true, LocalDateTime.now(), LocalDateTime.now());
            projectRepository.insertIntoProjectUser(currentId(),projectId, String.valueOf(Role.OWNER),null,LocalDateTime.now());
            return response;
        }else{
            if(authenticationMethod == null){
                throw new IllegalArgumentException("Please insert authentication method");
            }else if(authenticationMethod.name().equalsIgnoreCase(String.valueOf(AuthenticationMethod.TOKEN))){
                response = projectRepository.addProjectNameWithToken(projectId,strWithoutSpaces, false,authenticationMethod.name(),LocalDateTime.now(), LocalDateTime.now());
                projectRepository.insertIntoProjectUser(currentId(),projectId,String.valueOf(Role.OWNER),null,LocalDateTime.now());
                return response;
            }else if(authenticationMethod.name().equalsIgnoreCase(String.valueOf(AuthenticationMethod.APIKEY))){
                response = projectRepository.addProjectNameWithApiKey(projectId,strWithoutSpaces, false, authenticationMethod.name(), apiKey,LocalDateTime.now(), LocalDateTime.now());
                projectRepository.insertIntoProjectUser(currentId(),projectId,String.valueOf(Role.OWNER),null,LocalDateTime.now());
                return response;
            }else{
                throw new IllegalArgumentException("The authentication method is outside the defined scope.");
            }
        }
    }

    @Override
    public List<ResponseInfo> getAllInfoPublicProject() {

        List<UUID> projectId = projectRepository.getAllInfoProjectUserView(true);
        List<UUID> ResponseControllerId =  new ArrayList<>();
        HashMap<UUID, Integer> returnCountEndpointURL = new HashMap<>();
        for(UUID value : projectId) {
            List<UUID> controllerId = projectRepository.getControllerFromProjectId(value);
            ResponseControllerId.addAll(controllerId);

            if (ResponseControllerId.size() != 0) {
                for (UUID uuid : ResponseControllerId) {
                    List<UUID> countEndpoint = projectRepository.getAllEndpointOfEachController(uuid);
                    returnCountEndpointURL.put(value, countEndpoint.size());
                }
            } else {
                returnCountEndpointURL.put(value, 0);
            }
        }

        List<UUID> listUserId = new ArrayList<>();
        List<ProjectInfo> projectInfos = new ArrayList<>();
        List<ResponseUser> responseUserInfo = new ArrayList<>();

        //get info project
        IntStream.range(0, projectId.size()).forEach(i -> {
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), String.valueOf(Role.OWNER));
            listUserId.addAll(listUserIdOfProject);
            List<ProjectInfo> projectInfo = projectRepository.getProjectInfo(projectId.get(i));
            projectInfos.addAll(projectInfo);
            List<ResponseUser> userInfo = projectRepository.getDataUser(listUserId.get(i), projectId.get(i));
            responseUserInfo.addAll(userInfo);
        });

        Map<UUID, MergedObject> setAll = new HashMap<>();
        Map<UUID, MergedObject> responseAllInfo = new HashMap<>();

        List<MergedObject> mergedList = new ArrayList<>();

        List<ResponseProjectInfo> projectInfoList = new ArrayList<>();

        for (int i = 0; i < projectId.size(); i++) {
            ResponseProjectInfo responseProjectInfo = new ResponseProjectInfo();

            responseProjectInfo.setUrlEndpoint(returnCountEndpointURL.get(projectId.get(i)));
            responseProjectInfo.setProjectInfo(projectInfos.get(i));
            projectInfoList.add(responseProjectInfo);

        }

        for (int i = 0; i < projectId.size(); i++) {
            MergedObject mergedObject = new MergedObject();
            mergedObject.setProjectInfo(projectInfoList.get(i));

            mergedObject.setUserInfo(responseUserInfo.get(i));
            mergedList.add(mergedObject);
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
    public String updateProject(UUID projectId,String newProjectName) {
        List<UUID> getAllProject = projectRepository.getProjectIdById(currentId());
        UUID ownerId = projectRepository.getOwnerIdOfProject(projectId,String.valueOf(Role.OWNER));
        List<String> allProjectOfOwnerProject = projectRepository.getAllProjectName(ownerId);
        List<String> responseAllProjectName = projectRepository.getAllProjectName(currentId());

        if(!String.valueOf(ownerId).equalsIgnoreCase(String.valueOf(currentId()))){
            String userRole = projectRepository.getUserRolesInGroup(currentId(),projectId);
            String subRole = projectRepository.getSubRole(currentId(),projectId);
            if(userRole == null) {
                throw new IllegalArgumentException("This project is doesn't exist in your storage.");
            }else if(subRole.equalsIgnoreCase(String.valueOf(SubRole.EDITOR))){
                for (UUID id : getAllProject) {
                    if(id.equals(projectId)){
                            if(!allProjectOfOwnerProject.contains(newProjectName)){
                                if (responseAllProjectName.contains(newProjectName)) {
                                    throw new IllegalArgumentException("The project name must be unique.");
                                }
                                projectRepository.updateProjectName(newProjectName,projectId,LocalDateTime.now());
                                return  "The "+ newProjectName + " has been successfully updated.";
                            }
                        throw new IllegalArgumentException("The project name must be unique.");
                    }
                }
            }
            throw new IllegalArgumentException("You can only view.");
        }
        if (responseAllProjectName.contains(newProjectName)) {
            throw new IllegalArgumentException("The project name must be unique.");
        }
        projectRepository.updateProjectName(newProjectName,projectId,LocalDateTime.now());
        return  "The "+ newProjectName + " has been successfully updated.";
    }

    @Override
    public ResponseProjectCreation getSpecificApikey(UUID projectId) {
        UUID userId = projectRepository.getOwnerIdOfProject(projectId, String.valueOf(Role.OWNER));
        if(String.valueOf(userId).equalsIgnoreCase(String.valueOf(currentId()))){
            return  projectRepository.getSpecific(projectId,currentId());
        }
        throw new IllegalArgumentException("You are on the owner of project.");
    }

    @Override
//    public String removeMember(UUID projectId, UUID userId) {
//        List<UUID> getAllProject = projectRepository.getProjectIdById(currentId());
//        for (UUID pId : getAllProject) {
//            if (String.valueOf(pId).equalsIgnoreCase(String.valueOf(projectId))){
//                String groupRole = projectRepository.getGroupRole(currentId(),projectId);
//                if(groupRole == null){
//                    throw new NotFoundExceptionClass("This user have not been found in project.");
//                } else if(groupRole.equalsIgnoreCase(String.valueOf(Role.OWNER))){
//                    List<UUID> getAllUserInProject = projectRepository.getUserId(projectId);
//                    if (!getAllUserInProject.contains(userId)) {
//                        throw new NotFoundExceptionClass("This user not in the project.");
//                    }
//                    if(String.valueOf(userId).equalsIgnoreCase(String.valueOf(currentId()))){
//                        throw new IllegalArgumentException("You cannot remove yourself.");
//                    }
//                    projectRepository.removeUser(projectId,userId);
//                    return "Member removed successfully.";
//                }else{
//                    projectRepository.removeUser(projectId,userId);
//                    return "You have removed yourself successfully.";
//                }
//            }
//        }
//        throw new IllegalArgumentException("This project have not been found in your repository.");
//    }
    public String removeMember(UUID projectId, String username) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentName = authentication.getName();
        List<UUID> getAllProject = projectRepository.getProjectIdById(currentId());
        for (UUID pId : getAllProject) {
            if (String.valueOf(pId).equalsIgnoreCase(String.valueOf(projectId))) {
                String groupRole = projectRepository.getGroupRole(currentId(), projectId);
                if (groupRole == null) {
                    throw new NotFoundExceptionClass("This user have not been found in project.");
                } else if (groupRole.equalsIgnoreCase(String.valueOf(Role.OWNER))) {
//                    List<UUID> getAllUserInProject = projectRepository.getUserId(projectId);
                    List<String> getAllUsernameInProject = projectRepository.getAllUsernameByProjectId(projectId);
                    if (!getAllUsernameInProject.contains(username)) {
                        throw new NotFoundExceptionClass("This user not in the project.");
                    }
                    if (currentName.equalsIgnoreCase(username)) {
                        throw new IllegalArgumentException("You cannot remove yourself.");
                    }
                    projectRepository.removeUser(projectId, username);
                    return "Member removed successfully.";
                } else {
                    projectRepository.removeUser(projectId,username);
                    return "You have removed yourself successfully.";
                }
            }
        }
        throw new IllegalArgumentException("This project have not been found.");
    }

    @Override
    public List<ResponseInfo> getPublicOfOtherUser(String username) {
        UUID userId = projectRepository.getUserIdByUsername(username);
        List<UUID> projectId = projectRepository.getAllProjectIdForInfoForUser(userId);
        HashMap<UUID, Integer> responseCountEndpointURL = new HashMap<>();
        List<UUID> ResponseControllerId = new ArrayList<>();
        HashMap<UUID, Integer> returnCountEndpointURL;
        for (UUID value : projectId) {
            List<UUID> controllerId = projectRepository.getControllerFromProjectId(value);
            ResponseControllerId.addAll(controllerId);
            returnCountEndpointURL = new HashMap<>();
            if (ResponseControllerId.size() > 0) {
                for (UUID uuid : ResponseControllerId) {
                    List<UUID> countEndpoint = projectRepository.getAllEndpointOfEachController(uuid);
                    returnCountEndpointURL.put(value, countEndpoint.size());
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
            List<UUID> listUserIdOfProject = projectRepository.getListOwnerIdOfProject(projectId.get(i), String.valueOf(Role.OWNER));
            listUserId.addAll(listUserIdOfProject);
            List<ProjectInfo> projectInfo = projectRepository.getProjectInfo(projectId.get(i));
            projectInfos.addAll(projectInfo);
            List<ResponseUser> userInfo = projectRepository.getDataUser(listUserId.get(i), projectId.get(i));
            responseUserInfo.addAll(userInfo);
        });

        Map<UUID, MergedObject> setAll = new HashMap<>();
        Map<UUID, MergedObject> responseAllInfo = new HashMap<>();

        List<MergedObject> mergedList = new ArrayList<>();
        List<ResponseProjectInfo> projectInfoList = new ArrayList<>();

        IntStream.range(0, projectId.size()).forEach(i -> {
            ResponseProjectInfo responseProjectInfo = new ResponseProjectInfo();
            responseProjectInfo.setUrlEndpoint(responseCountEndpointURL.get(projectId.get(i)));
            responseProjectInfo.setProjectInfo(projectInfos.get(i));
            projectInfoList.add(responseProjectInfo);
        });
        IntStream.range(0, projectId.size()).forEach(i -> {
            MergedObject mergedObject = new MergedObject();
            mergedObject.setProjectInfo(projectInfoList.get(i));
            mergedObject.setUserInfo(responseUserInfo.get(i));
            mergedList.add(mergedObject);
        });
        IntStream.range(0, projectId.size()).forEach(i -> {
            setAll.put(projectId.get(i), mergedList.get(i));
            responseAllInfo.putAll(setAll);
        });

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
    public Integer getPrivateProjectSize(String username) {
        UUID userId = projectRepository.getUserIdByUsername(username);
        Integer sizePrivateProject = projectRepository.getPrivateProjectByUsername(userId).size();
        return sizePrivateProject;
    }

    @Override
    public String getMemberRoleInProject(UUID projectId) {
        List<UUID> projectIds = projectRepository.getAllProjectId();
        if (!projectIds.contains(projectId)) {
            throw new NotFoundExceptionClass("Project has not been found.");
        }

        String groupRole = projectRepository.getGroupRole(currentId(),projectId);
        if(groupRole == null){
            throw new IllegalArgumentException("You have not been found in this project.");
        }
        String subRole = projectRepository.getSubRole(currentId(),projectId);
        return groupRole.equalsIgnoreCase(String.valueOf(Role.OWNER))? groupRole: subRole;
    }

    @Override
    public String getProjectNameByProjectId(UUID projectId) {
        List<UUID> getAllProject = projectRepository.getAllProjectId();
        if (!getAllProject.contains(projectId)) {
            throw new NotFoundExceptionClass("Project has not been found.");
        }
        return projectRepository.getProjectNameByProjectId(projectId);
    }

    @Override
    public String getApiKey(UUID projectId) {
        String apiKey = projectRepository.getApikey(projectId);
        List<UUID> projectIds = projectRepository.getAllProjectIds(currentId());
        if(!projectIds.contains(projectId)){
            throw new NotFoundExceptionClass("This project has not been found in ur storage.");
        }
        if(apiKey == null){
            throw new NotFoundExceptionClass("This project is not private.");
        }
        return apiKey;
    }

    @Override
    public String addUserToProject(UUID userId, UUID projectId){

        UUID ownerId = projectRepository.getOwnerIdOfProject(projectId,"OWNER");
        List<UUID> allProject = projectRepository.getAllProjectIdByCurrentId(currentId());
        List<UUID> getAllProjectOfOwner = projectRepository.getAllProjectIdByOwerID(ownerId);
        if(getAllProjectOfOwner.contains(projectId)) {
            if(allProject.contains(projectId)){
                throw new IllegalArgumentException("You are already in project.");
            }
                    List<UUID> allUser = projectRepository.getAllUser();
                    for (UUID ids : allUser) {
                        if (String.valueOf(ids).equalsIgnoreCase(String.valueOf(userId))) {
                            List<UUID> eachProjectId = projectRepository.getAllProjectId();
                            for (UUID integer : eachProjectId) {
                                if (String.valueOf(integer).equalsIgnoreCase(String.valueOf(projectId))) {
                                    String userRoles = projectRepository.getUserRolesInGroup(userId, projectId);
                                    if (userRoles == null) {
                                        projectRepository.addUserToProject(userId, projectId, LocalDateTime.now());
                                        return "You have successfully collaborated.";
                                    } else {
                                        if (userRoles.equalsIgnoreCase(String.valueOf(Role.OWNER))) {
                                            throw new IllegalArgumentException("Ownership Already Established: You are the Project Owner");
                                        } else if (userRoles.equalsIgnoreCase(String.valueOf(Role.USER))) {
                                            throw new IllegalArgumentException("Existing Membership: This user are Already a Member of the Project");
                                        }
                                    }
                                }
                            }
                            throw new NotFoundExceptionClass("This project has not been found.");
                        }
                    }
                    throw new IllegalArgumentException("This account has not been registered yet.");
            }
            throw new IllegalArgumentException("Project is not exist.");

    }

    @Override
    public String addUserToManuallyProject(String gmail, UUID projectId, ProjectController.RoleUser roleUser){
        UUID userId = projectRepository.getCurrentId(gmail);
        List<UUID> allProject = projectRepository.getAllProjectIdByCurrentId(currentId());
        for (UUID id: allProject) {
            if(String.valueOf(id).equalsIgnoreCase(String.valueOf(projectId))){
                if(userId != null){
                    List<UUID> eachProjectId = projectRepository.getAllProjectId();
                    for (UUID integer : eachProjectId) {
                        if (Objects.equals(integer, projectId)) {
                            String userRoles = projectRepository.getUserRolesInGroup(userId, projectId);
                            if (userRoles == null) {
                                projectRepository.addUserToProjectManually(userId, projectId, roleUser.name(),LocalDateTime.now());
                                return "User Successfully Added - Project Collaboration Begins";
                            } else {
                                if (userRoles.equalsIgnoreCase(String.valueOf(Role.OWNER))) {
                                    throw new IllegalArgumentException("Ownership Already Established: You are the Project Owner");
                                } else if (userRoles.equalsIgnoreCase(String.valueOf(Role.USER))) {
                                    throw new IllegalArgumentException("Existing Membership: You are Already a Member of the Project");
                                }
                            }
                        }
                    }
                    throw new NotFoundExceptionClass("This project has not been found.");
                }
                throw new NotFoundExceptionClass("This account has not been registered yet.");
            }
        }
        throw new IllegalArgumentException("You are not owner of this project.");

    }

    @Override
    public String updateApiKey(String projectName,String newApiKey) {
        UUID currentId = projectRepository.getCurrentId(getUsernameOfCurrentUser());
        Boolean isPublic = projectRepository.checkPublic(currentId,projectName);

        UUID projectId = projectRepository.getProjectIdByProjectNameAndUser(projectName,currentId);
        if(projectId == null){
            throw new NotFoundExceptionClass("This project have not been found in your repository.");
        }
        UUID ownerId = projectRepository.getOwnerIdOfProject(projectId,"OWNER");
        List<UUID> member = projectRepository.getMemberId(projectId);

        if (member.contains(currentId)){
            if(!String.valueOf(ownerId).equalsIgnoreCase(String.valueOf(currentId))){
                throw new IllegalArgumentException("Illegal to change apikey.");
            }
        }

        String authenticationMethod = projectRepository.authenticationMethod(currentId,projectName);
        if(!isPublic){
            if(authenticationMethod.equalsIgnoreCase(String.valueOf(AuthenticationMethod.APIKEY))){
                projectRepository.updateApiKey(projectName,currentId,newApiKey);
                return "Apikey updated successfully.";
            }
            throw new IllegalArgumentException("This private project work for Token to access");
        }
        throw new IllegalArgumentException("This project cannot contain apikey.");
    }

    @Override
    public String deleteProject(String projectName) {

        UUID projectId = projectRepository.getProjectIdByProjectNameAndUser(projectName,currentId());
        if(projectId==null){
            throw new NotFoundExceptionClass("This project have not been found in your storage.");
        }
        List<UUID> getAllProject = projectRepository.getAllProjectIds(currentId());
        UUID ownerId = projectRepository.getOwnerIdOfProject(projectId,"OWNER");
        List<UUID> memberId = projectRepository.getMemberId(projectId);
        if(!String.valueOf(ownerId).equalsIgnoreCase(String.valueOf(currentId()))){
            if(!memberId.contains(currentId())){
                throw new IllegalArgumentException("You are not member of this project.");
            }
            throw new IllegalArgumentException("Illegal to delete project.");
        }
        if(!getAllProject.contains(projectId)){
            throw new NotFoundExceptionClass("This project have not been found in your storage.");
        }
        projectRepository.deleteProject(projectName);
        return "Project Delete Successfully";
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

    private Object extractFields(JsonNode node) {
        if (node.isObject()) {
            LinkedHashMap<String, Object> map = new LinkedHashMap<>();
            ObjectMapper mapper = new ObjectMapper();
            List<String> fieldNames = new ArrayList<>();

            node.fieldNames().forEachRemaining(fieldNames::add);
            for (String fieldName : fieldNames) {
                JsonNode fieldNode = node.get(fieldName);
                if (fieldNode.isValueNode()) {
                    if (fieldNode.isInt()) {
                        map.put(fieldName.toLowerCase(), fieldNode.asInt());
                    } else {
                        map.put(fieldName.toLowerCase(), fieldNode.asText());
                    }
                } else if (fieldNode.isObject()) {
                    Object nestedMap = extractFields(fieldNode);
                    map.put(fieldName.toLowerCase(), nestedMap);
                } else if (fieldNode.isArray()) {
                    var nestedList = mapper.convertValue(fieldNode, List.class);
                    map.put(fieldName.toLowerCase(), nestedList);
                }
            }
            return map;
        } else {
            if (node.isValueNode()) {
                if (node.isInt()) {
                    return node.asInt();
                } else {
                    return node.asText();
                }
            } else if (node.isArray()) {
                List<Object> list = new ArrayList<>();
                for (JsonNode arrayNode : node) {
                    list.add(extractFields(arrayNode));
                }
                return list;
            } else {
                return null;
            }
        }
    }

    @Override
    public List<ResponseInfo> sortMyProjectByName() {
        List<ResponseInfo> response = getAllInfoProject();
        Comparator<ResponseInfo> nameComparator = Comparator.comparing(o -> o.getInfo().getProjectInfo().getProjectInfo().getProjectName());
        response.sort(nameComparator);
        return response;
    }

    @Override
    public List<ResponseInfo> sortGroupProjectByDate() {
        List<ResponseInfo> groupProject = getGroupProjects();
        Comparator<ResponseInfo> nameComparator = (o1, o2) -> o2.getInfo().getProjectInfo().getProjectInfo().getCreatedDate().compareTo(o1.getInfo().getProjectInfo().getProjectInfo().getCreatedDate());
        groupProject.sort(nameComparator);
        return groupProject;
    }

    @Override
    public List<ResponseInfo> sortMyProjectByDate() {
        List<ResponseInfo> response = getAllInfoProject();
        Comparator<ResponseInfo> nameComparator = (o1, o2) -> o2.getInfo().getProjectInfo().getProjectInfo().getCreatedDate().compareTo(o1.getInfo().getProjectInfo().getProjectInfo().getCreatedDate());

//        Comparator<ResponseInfo> nameComparator = Comparator.comparing(o -> o.getInfo().getProjectInfo().getProjectInfo().getCreatedDate());
        response.sort(nameComparator);

        return response;
    }

    @Override
    public List<ResponseInfo> sortFavoriteProjectByName() {
        List<ResponseInfo> favoriteProjects = getFavoriteProject();
        Comparator<ResponseInfo> nameComparator = Comparator.comparing(o -> o.getInfo().getProjectInfo().getProjectInfo().getProjectName());
        favoriteProjects.sort(nameComparator);
        return favoriteProjects;
    }

    @Override
    public List<ResponseInfo> sortFavoriteProjectByDate() {
        List<ResponseInfo> favoriteProjects = getFavoriteProject();
        Comparator<ResponseInfo> nameComparator = (o1, o2) -> o2.getInfo().getProjectInfo().getProjectInfo().getCreatedDate().compareTo(o1.getInfo().getProjectInfo().getProjectInfo().getCreatedDate());

//        Comparator<ResponseInfo> nameComparator = Comparator.comparing(o -> o.getInfo().getProjectInfo().getProjectInfo().getCreatedDate());
        favoriteProjects.sort(nameComparator);
        return favoriteProjects;
    }

    @Override
    public List<ResponseInfo> sortGroupProjectByName(){
        List<ResponseInfo> groupProject = getGroupProjects();
        Comparator<ResponseInfo> nameComparator = Comparator.comparing(o -> o.getInfo().getProjectInfo().getProjectInfo().getProjectName());
        groupProject.sort(nameComparator);
        return groupProject;
    }



}
