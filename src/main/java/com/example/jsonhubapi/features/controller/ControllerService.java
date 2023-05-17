package com.example.jsonhubapi.features.controller;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface ControllerService {
    String insertController(Controller controller, Integer projectId);

    String updateController(String controllerName, Integer controllerId);

    String deleteController(Integer controllerId);

    List<String> getAll();

    List<String> endpointController(String controllerName);
}
