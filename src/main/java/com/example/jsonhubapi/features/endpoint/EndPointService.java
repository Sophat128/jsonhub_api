package com.example.jsonhubapi.features.endpoint;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Service
public interface EndPointService {
    String insertData(EndpointController.HttpMethod httpMethod, String data, String mockIdentify, UUID currentId, UUID controllerId, String route) throws JsonProcessingException;

    UUID getCurrentId(String usernameOfCurrentUser);

    String deleteEndpointByOwner(UUID currentEndpoint);

    Object getDataEndPoint(UUID endpoint) throws JsonProcessingException;

    String UpdateEndPoint(UUID endpoint, String newData, String httpMethod) throws JsonProcessingException;


    Object getData(String route) throws JsonProcessingException;

    void editURL(String path, String newPath);

    Object postData(UUID endpoint, String data) throws JsonProcessingException;

    Object deleteMethod(UUID route) throws JsonProcessingException;

    Object updateMethod(UUID route,String data) throws JsonProcessingException;

    UUID getEndpointURL(String route);

    List<ResponseListAndInfoEndpoint> getListEndpoint(UUID projectId, EndpointController.HttpMethod method) throws JsonProcessingException;
}
