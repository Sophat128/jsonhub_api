package com.example.jsonhubapi.features.controller;

import com.example.jsonhubapi.enumeration.Role;
import com.example.jsonhubapi.enumeration.SubRole;
import com.example.jsonhubapi.exception.NotFoundExceptionClass;
import com.example.jsonhubapi.features.project.EndpointResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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

        List<UUID> allProjectId = controllerRepository.getAllProjectOfCurrentId(currentId());
        String strWithoutSpaces = myController.getControllerName().replaceAll("\\s+", "");
        String projectName = controllerRepository.getProjectName(projectId);
        String username = controllerRepository.getUsername(getUsernameOfCurrentUser());
        String baseRoute = username+"/"+projectName+"/"+strWithoutSpaces;
        List<String> allController = controllerRepository.getAll(currentId(),projectId);
        String groupRole = controllerRepository.getRole(currentId(),projectId);
        String subRole = controllerRepository.getSubRole(currentId(),projectId);

        for (UUID pId : allProjectId) {
            if(String.valueOf(pId).equalsIgnoreCase(String.valueOf(projectId))){
                for (String name : allController) {
                    if(name.equals(strWithoutSpaces)){
                        throw new IllegalArgumentException(strWithoutSpaces+" is already exists");
                    }
                }
                if(groupRole.equals(String.valueOf(Role.OWNER)) || subRole.equals(String.valueOf(SubRole.EDITOR)) ) {
                    myController.setControllerName(strWithoutSpaces);
                    controllerRepository.insertController(myController,baseRoute, currentId(), projectId);
                    return "Controller "+strWithoutSpaces+ " create successfully.";
                }else if (subRole.equals(String.valueOf(SubRole.VIEWER))){
                    throw new IllegalArgumentException("You can only view...");
                }else if (groupRole.equals(null)){
                    throw new IllegalArgumentException("You're not member in this project");
                }else{
                    throw new IllegalArgumentException("You're not member in this project");
                }
            }
        }
        throw new IllegalArgumentException("This project has not been found.");

    }

    @Override
    public String updateController(String controllerName, UUID controllerId) {
        LocalDateTime updateDate = LocalDateTime.now();
        UUID projectId = controllerRepository.getProjectIdByController(controllerId);
        UUID ownerId = controllerRepository.getOwnerId(projectId,String.valueOf(Role.OWNER));
        List<String> allControllerName = controllerRepository.getAllControllerName(projectId);

        if(projectId == null){
            throw new IllegalArgumentException("This project have not been found in your storage.");
        }
        if(String.valueOf(ownerId).equalsIgnoreCase(String.valueOf(currentId()))){
            if(allControllerName.contains(controllerName)){
                throw new IllegalArgumentException("This controller name must be unique.");
            }
            controllerRepository.updateController(controllerName,controllerId,updateDate);
            return "Controller name updated successfully.";
        }else{
            String roles = controllerRepository.getSubRole(currentId(),projectId);
            if(roles == null){
                throw new IllegalArgumentException("Illegal to change the controller name.");
            }
            if(roles.equalsIgnoreCase(String.valueOf(SubRole.EDITOR))){
                if(allControllerName.contains(controllerName)){
                    throw new IllegalArgumentException("This controller name must be unique.");
                }
                controllerRepository.updateController(controllerName,controllerId,updateDate);
                return "Controller name updated successfully.";
            }
        }
        throw new IllegalArgumentException("You can only view.");
    }
    @Override
    public String deleteController(UUID controllerId) {
        UUID projectId = controllerRepository.getProjectId(controllerId);
        String groupRole = controllerRepository.getRole(currentId(),projectId);
        String subRole = controllerRepository.getSubRole(currentId(),projectId);

        if(groupRole.equals(String.valueOf(Role.OWNER)) || (groupRole.equals(String.valueOf(Role.USER)) && subRole.equals(String.valueOf(SubRole.EDITOR)))){
            controllerRepository.deleteController(controllerId,currentId());
            return "Controller had been deleted successfully.";
        }else if((groupRole.equals(String.valueOf(Role.USER)) && subRole.equals(String.valueOf(SubRole.VIEWER)))){
            throw new IllegalArgumentException("You can only View.");
        }
        throw new IllegalArgumentException("You're not the owner.");
    }
        public List<ResponseInfoController> getAll(String projectName) {
            List<ResponseInfoController> responseInfoControllers = new ArrayList<>();
            UUID projectId = controllerRepository.getProjectIdByName(projectName,currentId());

            List<String> controllerName = controllerRepository.getAll(currentId(), projectId);

            for (String name : controllerName) {
                ResponseInfoController responseInfoController = new ResponseInfoController();
                List<UUID> controllerId = controllerRepository.getControllerAllId(name, projectId, currentId());
                List<UUID> responseCountEndpointController = new ArrayList<>();
                for (UUID id : controllerId) {
                    List<UUID> countEndpointController = controllerRepository.countEndpointController(id);
                    responseCountEndpointController.addAll(countEndpointController);
                }
                responseInfoController.setControllerName(name);
                responseInfoController.setCountEndpointController(responseCountEndpointController.size());
                responseInfoControllers.add(responseInfoController);
            }
            return responseInfoControllers;
        }

    @Override
    public AllInfoController informationController(UUID projectId) throws JsonProcessingException {
        AllInfoController infoController = new AllInfoController();
        List<ControllerInfo> listControllerInfo = new ArrayList<>();

        List<String> controllerName = controllerRepository.getControllerNameByProjectId(projectId, currentId());
        List<UUID> controllerId = controllerRepository.getControllerIdByProjectId(projectId, currentId());
        List<UUID> getMember = controllerRepository.getAllMember(projectId);

        if(getMember.contains(currentId())){
            for (int i = 0; i < controllerName.size(); i++) {
                ControllerInfo controllerInfo = new ControllerInfo();
                controllerInfo.setControllerName(controllerName.get(i));

                List<EndpointResponse> listInfoEndpoint = controllerRepository.getListInfoEndpoint(controllerId.get(i));

                for (EndpointResponse endpointResponse : listInfoEndpoint) {
                    ObjectMapper objectMapper = new ObjectMapper();
                    objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode = objectMapper.readTree(endpointResponse.getResponseBody().toString());
                    Object responseBody = extractFields(jsonNode);

                    ObjectMapper objectMapper1 = new ObjectMapper();
                    objectMapper1.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode1 = objectMapper1.readTree(endpointResponse.getHeader().toString());
                    Object header = extractFields(jsonNode1);

                    ObjectMapper objectMapper2 = new ObjectMapper();
                    objectMapper2.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode2 = objectMapper.readTree(endpointResponse.getRequestBody().toString());
                    Object requestBody = extractFields(jsonNode2);

                    endpointResponse.setResponseBody(responseBody);
                    endpointResponse.setHeader(header);
                    endpointResponse.setRequestBody(requestBody);
                }

                controllerInfo.setEndpointResponse(listInfoEndpoint);
                listControllerInfo.add(controllerInfo);
            }
            infoController.setProjectId(String.valueOf(projectId));
            infoController.setControllerInfo(listControllerInfo);
            return infoController;
        }
        throw new IllegalArgumentException("You are not member of this project.");
    }
    @Override
    public UUID controllerId(String controllerName, UUID projectId) {
        List<UUID> getAllMember = controllerRepository.getAllMember(projectId);
        if(getAllMember.contains(currentId())){
            UUID controllerId = controllerRepository.getControllerID(controllerName,projectId);
            if(controllerId == null){
                throw new NotFoundExceptionClass("This controller have not been found in this project.");
            }
            return controllerId;
        }
        throw new IllegalArgumentException("You have not been found in this project.");
    }
    @Override
    public List<ResponseListAndInfoEndpoint> listEndpointController(String controllerName, UUID projectId) throws JsonProcessingException {
        String strWithoutSpaces = controllerName.replaceAll("\\s+", "");

        List<String> nameAllController = controllerRepository.getAllControllerName(projectId);
        UUID ownerId = controllerRepository.getOwnerId(projectId,String.valueOf(Role.OWNER));
        List<UUID> getAllMember = controllerRepository.getAllMember(projectId);
        List<UUID> allProjectId = controllerRepository.getAllProjectOfCurrentUser(ownerId);
        if(allProjectId.contains(projectId)){
            if(getAllMember.contains(currentId())){
                for (String name : nameAllController) {
                    if(name.equalsIgnoreCase(strWithoutSpaces)){
                        List<ResponseListAndInfoEndpoint> infoListEndpoint;
                        UUID controllerId = controllerRepository.getControllerIdByProjectIdAndControllerName(projectId,strWithoutSpaces);
                        infoListEndpoint = controllerRepository.getListEndpoint(controllerId);
                        ObjectMapper objectMapper = new ObjectMapper();
                        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                        for (ResponseListAndInfoEndpoint endpoint : infoListEndpoint) {
                            String headerJson = endpoint.getHeader().toString();
                            String requestBodyJson = endpoint.getRequestBody().toString();
                            String responseBodyJson = endpoint.getResponseBody().toString();

                            // Convert header field
                            JsonNode headerJsonNode = objectMapper.readTree(headerJson);
                            Object convertedHeader = extractFields(headerJsonNode);
                            endpoint.setHeader(convertedHeader != null ? convertedHeader : null);

                            // Convert requestBody field
                            JsonNode requestBodyJsonNode = objectMapper.readTree(requestBodyJson);
                            Object convertedRequestBody = extractFields(requestBodyJsonNode);
                            endpoint.setRequestBody(convertedRequestBody != null ? convertedRequestBody : null);

                            // Convert responseBody field
                            JsonNode responseBodyJsonNode = objectMapper.readTree(responseBodyJson);
                            Object convertedResponseBody = extractFields(responseBodyJsonNode);
                            endpoint.setResponseBody(convertedResponseBody != null ? convertedResponseBody : null);
                        }
                        return infoListEndpoint;
                    }
                }
                throw new IllegalArgumentException("This controller have not been found in the project.");
            }
            throw new IllegalArgumentException("You have not been found as member in this project.");
        }
        throw new IllegalArgumentException("This project has not been found.");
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
