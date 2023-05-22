package com.example.jsonhubapi.features.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ControllerServiceImpl implements ControllerService{

    private final ControllerRepository controllerRepository;

    public ControllerServiceImpl(ControllerRepository controllerRepository) {
        this.controllerRepository = controllerRepository;
    }

    @Override
    public String insertController(Controller myController, UUID projectId) {

        List<String> allController = controllerRepository.getAll(currentId(),projectId);
        String groupRole = controllerRepository.getRole(currentId(),projectId);
        String subRole = controllerRepository.getSubRole(currentId(),projectId);
        for (String name : allController) {
            if(name.equals(myController.getControllerName())){
                return  myController.getControllerName()+" Is Already Exists";
            }
        }
        if(groupRole.equals("OWNER") || (groupRole.equals("USER") && subRole.equals("EDITOR")) ) {
            controllerRepository.insertController(myController, currentId(), projectId);
            return "Add Controller Successful..!";
        }else if (subRole.equals("VIEW_ONLY")){
            return "You can only View...";
        }else if (groupRole.equals(null)){
            return "Project doesn't Exist";
        }else{
            return "You're not member in this project";

        }
    }

    @Override
    public String updateController(String controllerName, UUID controllerId) {
        LocalDateTime updateDate = LocalDateTime.now();
        UUID projectId = controllerRepository.getProjectIdByController(controllerId);
        UUID ownerId = controllerRepository.getOwnerId(projectId,"OWNER");
        if(ownerId == null){
            return controllerName+" Doesn't exits";
        }else if(ownerId.equals(currentId())){
            controllerRepository.updateController(controllerName,controllerId,updateDate);
            return "Successfully";
        }else{
            String roles = controllerRepository.getRole(currentId(),projectId);
            if(roles.equals(null)){
                return "You're not member in this Groups";
            }else if (roles.equals("EDITOR")){
                controllerRepository.updateController(controllerName,controllerId,updateDate);
                return "Successfully";
            }else{
                return "You can only View";
            }
        }
    }

    @Override
    public String deleteController(UUID controllerId) {
        UUID projectId = controllerRepository.getProjectId(controllerId);
        String groupRole = controllerRepository.getRole(currentId(),projectId);
        String subRole = controllerRepository.getSubRole(currentId(),projectId);

        if(groupRole.equals("OWNER") || (groupRole.equals("USER") && subRole.equals("EDITOR"))){
            controllerRepository.deleteController(controllerId,currentId());
            return "Successfully";
        }else if((groupRole.equals("USER") && subRole.equals("VIEW_ONLY"))){
            return "You can only View.";
        }
        return "You're not the owner.";
    }

    @Override
    public List<String> endpointController(String controllerName, UUID projectId) {
        UUID controllerId = controllerRepository.getControllerId(controllerName,projectId,currentId());
        List<String> getControllerName = controllerRepository.getControllerName(projectId);
        List<String> responses = new ArrayList<>();
        for (String name: getControllerName) {
            if(controllerName.equals(name)){
                List<UUID> url = controllerRepository.getEndpointURL(controllerId);
                for (UUID s: url) {
                    responses.add("http://localhost:8080/api/mock/"+s);
                    return responses;
                }
            }
        }
        return null;
    }

    @Override
    public List<String> getAll(UUID projectId) {
        return controllerRepository.getAll(currentId(),projectId);
    }

    UUID currentId(){
        return controllerRepository.getCurrentId(getUsernameOfCurrentUser());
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
