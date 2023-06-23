package com.example.jsonhubapi.features.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface ControllerService {
    String insertController(Controller controller, UUID projectId);

    String updateController(String controllerName, UUID controllerId);

    String deleteController(UUID controllerId);

    List<String> endpointController(String controllerName, UUID projectId);

    List<ResponseInfoController> getAll(String projectName);

    AllInfoController informationController(UUID projectId) throws JsonProcessingException;

    UUID controllerId(String controllerName, UUID projectId);

    List<ResponseListAndInfoEndpoint> listEndpointController(String controllerName, UUID projectId) throws JsonProcessingException;

}
