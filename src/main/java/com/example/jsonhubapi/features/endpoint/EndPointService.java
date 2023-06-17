package com.example.jsonhubapi.features.endpoint;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface EndPointService {
    Object insertData(EndpointController.HttpMethod httpMethod, String data, String mockIdentify, UUID currentId, UUID controllerId, String route, String baseApiUrl) throws JsonProcessingException;
    UUID getCurrentId(String usernameOfCurrentUser);
    String deleteEndpointByOwner(UUID currentEndpoint);
    String UpdateEndPoint(UUID endpoint, String newData, String httpMethod) throws JsonProcessingException;
    Object getData(String route) throws JsonProcessingException;
    String editURL(String path, String newPath,String baseApiUrl,UUID endpointId);
    Object postData(String route, String data) throws JsonProcessingException;
    List<ResponseListAndInfoEndpoint> getListEndpoint(UUID projectId, EndpointController.HttpMethod method) throws JsonProcessingException;
    Object PutData(String route, String data) throws JsonProcessingException;
    Object accessEndpoint(String route, String apiKey) throws JsonProcessingException;
    Object accessPOSTRequestURL(String route, String apiKey, String data) throws JsonProcessingException;
    Object accessPUTRequestURL(String route, String apiKey, String data) throws JsonProcessingException;
    Object accessDeleteRequestURL(String route, String apiKey) throws JsonProcessingException;
}
