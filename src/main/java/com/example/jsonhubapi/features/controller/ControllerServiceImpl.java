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
    public String insertController(Controller myController, Integer projectId) {
        List<String> allController = controllerRepository.getAll(currentId());
        System.out.println(allController);
        for (String name : allController) {
            if(name.equals(myController.getControllerName())){
                return  myController.getControllerName()+" Is Already Exists";
            }
        }
        controllerRepository.insertController(myController, currentId(), projectId);
        return "Add Controller Successful..!";
    }

    @Override
    public String updateController(String controllerName, Integer controllerId) {
        LocalDateTime updateDate = LocalDateTime.now();
        Integer projectId = controllerRepository.getProjectIdByController(controllerId);
        UUID ownerId = controllerRepository.getOwnerId(projectId);
        if(ownerId == null){
            return controllerName+" Doesn't exits";
        }else if(ownerId.equals(currentId())){
            controllerRepository.updateController(controllerName,controllerId,updateDate);
            return "Successfully";
        }else{
            String roles = controllerRepository.getRoles(currentId(),projectId);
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
    public String deleteController(Integer controllerId) {
        Integer projectId = controllerRepository.getProjectId(controllerId);
        UUID ownerId = controllerRepository.getOwnerId(projectId);
        if(currentId().equals(ownerId)){
            controllerRepository.deleteController(controllerId,currentId());
            return "Successfully";
        }
        return "You're not the owner.";
    }

    @Override
    public List<String> getAll() {
        return controllerRepository.getAll(currentId());
    }

    @Override
    public List<String> endpointController(String controllerName) {
        Integer controllerId = controllerRepository.getControllerId(controllerName,currentId());
        List<UUID> url = controllerRepository.getEndpointURL(controllerId);
        List<String> responses = new ArrayList<>();
        for (UUID s: url) {
            responses.add("http://localhost:8080/api/mock/"+s);
        }
        return responses;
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
