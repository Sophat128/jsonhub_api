package com.example.jsonhubapi.features.endpoint;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public interface EndPointService {
    void insertData(UUID endpointName, String data, String mockIdentify, UUID currentId, Integer controllerId) throws JsonProcessingException;

    UUID getCurrentId(String usernameOfCurrentUser);

    UUID getUserIdByEmail(String email);

    String getControllerName(Integer controllerId);

    void insertUrl(UUID endpointName, String currentUsername, String controllerName,String version, String jsonData) throws JsonProcessingException;

    void editURL(UUID endpointData, String username, String controllerName);

    UUID getEndpointCustom(String customize) throws JsonProcessingException;

    String deleteEndpointByOwner(UUID currentId, String controllerName, UUID currentEndpoint);

    Object getDataEndPoint(UUID endpoint) throws JsonProcessingException;

    void UpdateThis(String customize1);

    String UpdateEndPoint(UUID endpoint, String newData) throws JsonProcessingException;

}
