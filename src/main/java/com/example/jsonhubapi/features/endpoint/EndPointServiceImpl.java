package com.example.jsonhubapi.features.endpoint;

import com.example.jsonhubapi.enumeration.AuthenticationMethod;
import com.example.jsonhubapi.enumeration.HttpMethod;
import com.example.jsonhubapi.enumeration.Role;
import com.example.jsonhubapi.enumeration.SubRole;
import com.example.jsonhubapi.exception.NotFoundExceptionClass;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class EndPointServiceImpl implements EndPointService {

    private final EndPointRepository endPointRepository;

    String jsonString;
    public EndPointServiceImpl(EndPointRepository endPointRepository) {
        this.endPointRepository = endPointRepository;
    }

    @Override
    public Object insertData(EndpointController.HttpMethod httpMethod, String data, String mockIdentify, UUID currentId, UUID controllerId, String path,String baseApiUrl) throws JsonProcessingException {

        UUID projectId = endPointRepository.getProjectIdByControllerId(controllerId);
        Boolean projectPrivacy = endPointRepository.getPrivacy(projectId);
        UUID ownerId = endPointRepository.getOwnerId(projectId);
        String groupRole = endPointRepository.getUserRolesInGroup(currentId,projectId);
        String subRole = endPointRepository.getSubRoles(currentId,projectId);
        ResponseEndpointInPublicProject responsePublic = new ResponseEndpointInPublicProject();
        ResponseEndpointInPrivateProject responsePrivate = new ResponseEndpointInPrivateProject();

        List<UUID> allControllerId = endPointRepository.getAllController(ownerId,projectId);
        for (UUID cId : allControllerId) {
            if(String.valueOf(cId).equalsIgnoreCase(String.valueOf(controllerId))){
                if(groupRole.equalsIgnoreCase(String.valueOf(Role.OWNER)) || (groupRole.equalsIgnoreCase(String.valueOf(Role.USER)) && subRole.equalsIgnoreCase(String.valueOf(SubRole.EDITOR)))){
                    String baseRoute = endPointRepository.getBaseRoute(controllerId);
                    UUID endpointName = UUID.randomUUID();
                    try {
                        ObjectMapper objectMapper = new ObjectMapper();
                        Object object = objectMapper.readValue(data, Object.class);
                        jsonString = objectMapper.writeValueAsString(object);
                    } catch (JsonProcessingException e) {
                        jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
                    }
                    String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
                    ObjectMapper objectMapper = new ObjectMapper();
                    Object object = objectMapper.readValue(sanitizedData, Object.class);
                    String myJson = objectMapper.writeValueAsString(object);

                    if(httpMethod.name().equalsIgnoreCase(String.valueOf(HttpMethod.GET))){
                        List<String> checkPath = endPointRepository.getPath(controllerId);
                        for (String s : checkPath) {
                            if (s.equalsIgnoreCase(path)) {
                                throw new IllegalArgumentException("This route is already exists.");
                            }
                        }
                        responsePublic.setRequestURL(baseApiUrl+ "/api/get/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURL(baseApiUrl+ "/api/get/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithApikey(baseApiUrl+ "/api/authorization/get/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithToken(baseApiUrl+ "/api/get/"+baseRoute +"/"+ path);
                        endPointRepository.methodGET(httpMethod.name(),endpointName, myJson,myJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
                        return  projectPrivacy? responsePublic : responsePrivate;
                    }else if(httpMethod.name().equalsIgnoreCase(String.valueOf(HttpMethod.POST))){

                        List<String> checkPath = endPointRepository.getPath(controllerId);
                        for (String s : checkPath){
                            if (s.equalsIgnoreCase(path)) {
                                throw new IllegalArgumentException("This route is already exists.");
                            }
                        }
                        endPointRepository.methodPOST(httpMethod.name(),endpointName, myJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
                        responsePublic.setRequestURL(baseApiUrl+ "/api/post/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURL(baseApiUrl+ "/api/post/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithToken(baseApiUrl+ "/api/get/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithApikey(baseApiUrl+ "/api/post/"+baseRoute +"/"+ path);
                        return  projectPrivacy? responsePublic : responsePrivate;
                    }else if(httpMethod.name().equalsIgnoreCase(String.valueOf(HttpMethod.DELETE))){

                        String responseBody = "Data delete Successfully.";
                        try {
                            ObjectMapper obj = new ObjectMapper();
                            Object myobj = obj.readValue(responseBody, Object.class);
                            jsonString = obj.writeValueAsString(myobj);
                        } catch (JsonProcessingException e) {
                            jsonString = "\"" + responseBody.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
                        }
                        String objData = jsonString.replaceAll("[\u0000-\u001f]", "");
                        ObjectMapper mapper = new ObjectMapper();
                        Object obj1 = mapper.readValue(objData, Object.class);
                        String toJson = mapper.writeValueAsString(obj1);

                        List<String> checkPath = endPointRepository.getPath(controllerId);
                        for (String s : checkPath){
                            if (s.equalsIgnoreCase(path)) {
                                throw new IllegalArgumentException("This route is already exists.");
                            }
                        }
                        endPointRepository.methodDELETE(httpMethod.name(),endpointName,myJson,toJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
                        responsePublic.setRequestURL(baseApiUrl+ "/api/delete/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURL(baseApiUrl+ "/api/delete/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithApikey(baseApiUrl+ "/api/authorization/delete/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithApikey(baseApiUrl+ "/api/delete/"+baseRoute +"/"+ path);
                        return  projectPrivacy? responsePublic : responsePrivate;
                    }else if(httpMethod.name().equalsIgnoreCase(String.valueOf(HttpMethod.PUT))){

                        List<String> checkPath = endPointRepository.getPath(controllerId);
                        for (String s : checkPath){
                            if (s.equalsIgnoreCase(path)) {
                                throw new IllegalArgumentException("This route is already exists.");
                            }
                        }
                        endPointRepository.methodUPDATE(httpMethod.name(),endpointName,myJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
                        responsePublic.setRequestURL(baseApiUrl+ "/api/put/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURL(baseApiUrl+ "/api/put/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithApikey(baseApiUrl+ "/api/authorization/put/"+baseRoute +"/"+ path);
                        responsePrivate.setRequestURLWithApikey(baseApiUrl+ "/api/put/"+baseRoute +"/"+ path);
                        return  projectPrivacy? responsePublic : responsePrivate;
                    }else{
                        throw new IllegalArgumentException("AuthenticationMethod isn't in the scope.");
                    }
                }
                throw new IllegalArgumentException("You can only view.");
            }
        }
        throw new IllegalArgumentException("This controller has not been found.");
    }

    @Override
    public String UpdateEndPoint(UUID endpoint, String newData, String httpMethod) throws JsonProcessingException {

        UUID controllerId = endPointRepository.getControllerID(endpoint);
        UUID projectId = endPointRepository.getProjectIdByControllerId(controllerId);
        String groupRole = endPointRepository.getUserRolesInGroup(currentId(),projectId);
        String subRole = endPointRepository.getSubRoles(currentId(),projectId);

        if(groupRole == null){
            throw new IllegalArgumentException("Illegal to update endpoint.");
        }
            if(groupRole.equalsIgnoreCase(String.valueOf(Role.OWNER)) || (groupRole.equalsIgnoreCase(String.valueOf(Role.USER)) && subRole.equalsIgnoreCase(String.valueOf(SubRole.EDITOR)))){
                String checkAuthenticationMethod = endPointRepository.getAuthenticationMethodById(endpoint);
                if(checkAuthenticationMethod.equalsIgnoreCase(httpMethod)){
                    LocalDateTime updatedDate = LocalDateTime.now();
                    try{
                        ObjectMapper objectMapper = new ObjectMapper();
                        Object object = objectMapper.readValue(newData, Object.class);
                        jsonString = objectMapper.writeValueAsString(object);
                    } catch (JsonProcessingException e) {
                        jsonString = "\"" + newData.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
                    }
                    String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
                    ObjectMapper objectMapper = new ObjectMapper();
                    Object object = objectMapper.readValue(sanitizedData, Object.class);
                    String myJson = objectMapper.writeValueAsString(object);

                    if(httpMethod.equalsIgnoreCase(String.valueOf(HttpMethod.GET))){
                        endPointRepository.updateEndpoint(endpoint,myJson,updatedDate);
                        return "Update Successfully";
                    } else if (httpMethod.equalsIgnoreCase(String.valueOf(HttpMethod.POST))) {
                        endPointRepository.updateEndpoint(endpoint,myJson,updatedDate);
                        return "Update Successfully";
                    } else if (httpMethod.equalsIgnoreCase(String.valueOf(HttpMethod.PUT))) {
                        endPointRepository.updateEndpoint(endpoint,myJson,updatedDate);
                        return "Update Successfully";
                    } else if (httpMethod.equalsIgnoreCase(String.valueOf(HttpMethod.DELETE))) {
                        String responseBody = "Data delete Successfully.";
                        try {
                            ObjectMapper obj = new ObjectMapper();
                            Object myobj = obj.readValue(responseBody, Object.class);
                            jsonString = obj.writeValueAsString(myobj);
                        } catch (JsonProcessingException e) {
                            jsonString = "\"" + responseBody.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
                        }
                        String objData = jsonString.replaceAll("[\u0000-\u001f]", "");
                        ObjectMapper mapper = new ObjectMapper();
                        Object obj1 = mapper.readValue(objData, Object.class);
                        String toJson = mapper.writeValueAsString(obj1);
                        endPointRepository.updateEndpointMethodDELETE(endpoint,toJson,myJson,updatedDate);
                        return "Update Successfully";
                    } else{
                        throw new NotFoundExceptionClass("Please provide authentication method.");
                    }
                }
                throw new IllegalArgumentException("This endpoint is not for Method "+httpMethod+".");
            }
            throw new IllegalArgumentException("You can only view.");
    }


    @Override
    public ResponseEntity<Object> getData(String route) throws JsonProcessingException {
        //Get ResponseBody
        String data = endPointRepository.getData(route).toString();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode = objectMapper.readTree(data);
        Object response =  extractFields(jsonNode);

        return ResponseEntity.ok(response);
    }
    @Override
    public String editURL(String path, String newPath, String baseApiUrl, UUID endpointId) {

        String authenticationMethod = endPointRepository.getAuthenticationMethodByPath(path);
        UUID controllerId = endPointRepository.getControllerIdByEndpointId(endpointId,path);
        UUID projectId = endPointRepository.getProjectIdByControllerId(controllerId);
        UUID ownerId = endPointRepository.getOwnerIdByProject(projectId);
        String groupRole = endPointRepository.getUserRolesInGroup(currentId(),projectId);
        String subRole = endPointRepository.getSubRoles(currentId(),projectId);
        String baseRoute = endPointRepository.getBaseRoute(controllerId);
        List<String> getAllPath = endPointRepository.getAllPath(controllerId);

        if(controllerId == null){
            throw new IllegalArgumentException("This URL have not been found.");
        }
        if(groupRole == null || (groupRole.equalsIgnoreCase(String.valueOf(Role.USER)) && subRole.equalsIgnoreCase(String.valueOf(SubRole.VIEWER)))){
            throw new IllegalArgumentException("You can only view.");
        }

        if(String.valueOf(ownerId).equalsIgnoreCase(String.valueOf(currentId()))){
            for (String paths : getAllPath) {
                if(paths.equalsIgnoreCase(newPath)){
                    throw new IllegalArgumentException("New path is already exists.");
                }
            }
            if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.GET))){
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/get/"+baseRoute+"/"+newPath;
            } else if (authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.POST))) {
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/post/"+baseRoute+"/"+newPath;
            }else if (authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.PUT))) {
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/put/"+baseRoute+"/"+newPath;
            }else if (authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.DELETE))) {
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/delete/"+baseRoute+"/"+newPath;
            }
        }
        if(groupRole.equalsIgnoreCase(String.valueOf(Role.OWNER)) || (groupRole.equalsIgnoreCase(String.valueOf(Role.USER))&& subRole.equalsIgnoreCase(String.valueOf(SubRole.EDITOR)))){
            for (String paths : getAllPath) {
                if(paths.equalsIgnoreCase(newPath)){
                    throw new IllegalArgumentException("New path is already exists.");
                }
            }
            if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.GET))){
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/get/"+baseRoute+"/"+newPath;
            } else if (authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.POST))) {
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/post/"+baseRoute+"/"+newPath;
            }else if (authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.PUT))) {
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/put/"+baseRoute+"/"+newPath;
            }else if (authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.DELETE))) {
                endPointRepository.editURL(path,newPath);
                return baseApiUrl+"api/delete/"+baseRoute+"/"+newPath;
            }
        }
        return "";
    }

    @Override
    public ResponseEntity<String> postData(String route, String data) throws JsonProcessingException {
        UUID endpoint = endPointRepository.getEndpointURL(route);
        String authenticationMethod = endPointRepository.getAuthenticationMethod(route);
        if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.POST))){
            //Getting Request_body
            String postDataResponse = endPointRepository.getRequestBody(route).get("request_body").toString();
            ObjectMapper obj = new ObjectMapper();
            obj.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
            JsonNode jsonNode = obj.readTree(postDataResponse);
            Object returnData = extractFields(jsonNode);
            //Sending Data
            try{
                ObjectMapper objectMapper = new ObjectMapper();
                Object object = objectMapper.readValue(data, Object.class);
                jsonString = objectMapper.writeValueAsString(object);
            } catch (JsonProcessingException e) {
                jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
            }
            String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
            ObjectMapper objectMapper = new ObjectMapper();
            Object object = objectMapper.readValue(sanitizedData, Object.class);

            String myJson = objectMapper.writeValueAsString(object);
            endPointRepository.postData(endpoint,myJson);
            //Getting ResponseBody
            String responseBody = endPointRepository.getDataEndPoint(route).get("response_body").toString();
            ObjectMapper objResponse = new ObjectMapper();
            objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
            JsonNode jsonNode1 = objResponse.readTree(responseBody);
            Object returnResponse = extractFields(jsonNode1);

            assert returnData != null;

            JsonNode returnDataNode = obj.valueToTree(returnData);
            JsonNode returnResponseNode = objResponse.valueToTree(returnResponse);

            boolean hasCommonKey = false;
            Iterator<String> fieldNames = returnDataNode.fieldNames();
            while (fieldNames.hasNext()) {
                String key = fieldNames.next();
                if (returnResponseNode.has(key)) {
                    hasCommonKey = true;
                    break;
                }
            }
            if(hasCommonKey){
                return ResponseEntity.ok("Data posted successfully.");
            }
            return ResponseEntity.badRequest().body("Bad Request: The data is different from the requirement.");
        }
        throw new IllegalArgumentException("This routes is not Method `POST` ");
    }
    @Override
    public List<ResponseListAndInfoEndpoint> getListEndpoint(UUID projectId, EndpointController.HttpMethod method) throws JsonProcessingException {
        List<ResponseListAndInfoEndpoint> infoListEndpoint;
        List<ResponseListAndInfoEndpoint> responseInfoListEndpoint = new ArrayList<>();

        List<UUID> controllerId = endPointRepository.getAllControllerId(projectId);
        for (UUID uuid : controllerId) {
            infoListEndpoint = endPointRepository.getListEndpointAndInfo(uuid, method.name());
            responseInfoListEndpoint.addAll(infoListEndpoint);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);

        for (ResponseListAndInfoEndpoint endpoint : responseInfoListEndpoint) {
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
        return responseInfoListEndpoint;
    }

    @Override
    public Object PutData(String route, String data) throws JsonProcessingException {
        UUID endpoint = endPointRepository.getEndpointURL(route);
        String authenticationMethod = endPointRepository.getAuthenticationMethod(route);
        if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.PUT))){

            //Getting Request_body
            String postDataResponse = endPointRepository.getRequestBody(route).get("request_body").toString();
            ObjectMapper obj = new ObjectMapper();
            obj.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
            JsonNode jsonNode = obj.readTree(postDataResponse);
            Object returnData = extractFields(jsonNode);

            //Sending Data
            try{
                ObjectMapper objectMapper = new ObjectMapper();
                Object object = objectMapper.readValue(data, Object.class);
                jsonString = objectMapper.writeValueAsString(object);
            } catch (JsonProcessingException e) {
                jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
            }
            String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
            ObjectMapper objectMapper = new ObjectMapper();
            Object object = objectMapper.readValue(sanitizedData, Object.class);

            String myJson = objectMapper.writeValueAsString(object);
            endPointRepository.postData(endpoint,myJson);
            //Getting ResponseBody
            String responseBody = endPointRepository.getDataEndPoint(route).get("response_body").toString();
            ObjectMapper objResponse = new ObjectMapper();
            objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
            JsonNode jsonNode1 = objResponse.readTree(responseBody);
            Object returnResponse = extractFields(jsonNode1);

            assert returnData != null;

            JsonNode returnDataNode = obj.valueToTree(returnData);
            JsonNode returnResponseNode = objResponse.valueToTree(returnResponse);

            boolean hasCommonKey = false;
            Iterator<String> fieldNames = returnDataNode.fieldNames();
            while (fieldNames.hasNext()) {
                String key = fieldNames.next();
                if (returnResponseNode.has(key)) {
                    hasCommonKey = true;
                    break;
                }
            }
            if(hasCommonKey){
                return ResponseEntity.ok("Data updated successfully.");
            }
            return ResponseEntity.badRequest().body("Bad Request: The data is different from the requirement.");
        }
        throw new IllegalArgumentException("This routes is not Method `PUT` ");
    }

    @Override
    public Object accessEndpoint(String route, String apiKey) throws JsonProcessingException {
        String[] components = route.split("/");
        String username = components[0];
        String projectName = components[1];
        boolean isPublic = endPointRepository.isPublic(projectName,username);
        String checkApiKey = endPointRepository.getApikey(projectName,username);
        String checkAuthentication = endPointRepository.getAuthenticationMethods(projectName,username);
        String authenticationMethod = endPointRepository.getAuthenticationMethod(route);

        if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.GET))) {
            if (isPublic) {
                String data = endPointRepository.getData(route).toString();
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                JsonNode jsonNode = objectMapper.readTree(data);
                return extractFields(jsonNode);
            }
            if (checkAuthentication.equalsIgnoreCase(String.valueOf(AuthenticationMethod.APIKEY))) {
                if (apiKey == null) {
                    throw new IllegalArgumentException("Need apikey to access.");
                }
                if (apiKey.equalsIgnoreCase(checkApiKey)) {
                    String data = endPointRepository.getData(route).toString();
                    ObjectMapper objectMapper = new ObjectMapper();
                    objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode = objectMapper.readTree(data);
                    return extractFields(jsonNode);
                }
                throw new IllegalArgumentException("ApiKey isn't Correct");
            }
            throw new IllegalArgumentException("Only access with Token.");
        }
        throw new IllegalArgumentException("This routes is not Method `GET` ");
    }

    @Override
    public Object accessPOSTRequestURL(String route, String apiKey, String requestData) throws JsonProcessingException {
        String[] components = route.split("/");
        String username = components[0];
        String projectName = components[1];
        boolean isPublic = endPointRepository.isPublic(projectName,username);
        String checkApiKey = endPointRepository.getApikey(projectName,username);
        String checkAuthentication = endPointRepository.getAuthenticationMethods(projectName,username);
        UUID endpoint = endPointRepository.getEndpointURL(route);
        String authenticationMethod = endPointRepository.getAuthenticationMethod(route);

        if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.POST))){
        if(isPublic){
            String data = endPointRepository.getData(route).toString();
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
            JsonNode jsonNode = objectMapper.readTree(data);
            return extractFields(jsonNode);
        }

        if(checkAuthentication.equalsIgnoreCase(String.valueOf(AuthenticationMethod.APIKEY))){
            if(apiKey == null){
                throw new IllegalArgumentException("Need apikey to access.");
            }

            if(apiKey.equalsIgnoreCase(checkApiKey)){
                    //Getting Request_body
                    String postDataResponse = endPointRepository.getRequestBody(route).get("request_body").toString();
                    ObjectMapper obj = new ObjectMapper();
                    obj.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode = obj.readTree(postDataResponse);
                    Object returnData = extractFields(jsonNode);

                    //Sending Data
                    try{
                        ObjectMapper objectMapper = new ObjectMapper();
                        Object object = objectMapper.readValue(requestData, Object.class);
                        jsonString = objectMapper.writeValueAsString(object);
                    } catch (JsonProcessingException e) {
                        jsonString = "\"" + requestData.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
                    }
                    String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
                    ObjectMapper objectMapper = new ObjectMapper();
                    Object object = objectMapper.readValue(sanitizedData, Object.class);

                    String myJson = objectMapper.writeValueAsString(object);
                    endPointRepository.postData(endpoint,myJson);

                    //Getting ResponseBody
                    String responseBody = endPointRepository.getDataEndPoint(route).get("response_body").toString();
                    ObjectMapper objResponse = new ObjectMapper();
                    objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode1 = objResponse.readTree(responseBody);
                    Object returnResponse = extractFields(jsonNode1);

                    assert returnData != null;

                    JsonNode returnDataNode = obj.valueToTree(returnData);
                    JsonNode returnResponseNode = objResponse.valueToTree(returnResponse);

                    boolean hasCommonKey = false;
                    Iterator<String> fieldNames = returnDataNode.fieldNames();
                    while (fieldNames.hasNext()) {
                        String key = fieldNames.next();
                        if (returnResponseNode.has(key)) {
                            hasCommonKey = true;
                            break;
                        }
                    }
                    if(hasCommonKey){
                        return ResponseEntity.ok("Data posted successfully.");
                    }
                    return ResponseEntity.badRequest().body("Bad Request: The data is different from the requirement.");
            }
            throw new IllegalArgumentException("ApiKey isn't Correct");
        }
        throw new IllegalArgumentException("Only access with Token.");
        }
        throw new IllegalArgumentException("This routes is not Method `POST` ");
    }

    @Override
    public Object accessPUTRequestURL(String route, String apiKey, String requestData) throws JsonProcessingException {
        String[] components = route.split("/");
        String username = components[0];
        String projectName = components[1];
        boolean isPublic = endPointRepository.isPublic(projectName,username);
        String checkApiKey = endPointRepository.getApikey(projectName,username);
        String checkAuthentication = endPointRepository.getAuthenticationMethods(projectName,username);
        UUID endpoint = endPointRepository.getEndpointURL(route);
        String authenticationMethod = endPointRepository.getAuthenticationMethod(route);

        if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.PUT))){
            if(isPublic){
                String data = endPointRepository.getData(route).toString();
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                JsonNode jsonNode = objectMapper.readTree(data);
                return extractFields(jsonNode);
            }

            if(checkAuthentication.equalsIgnoreCase(String.valueOf(AuthenticationMethod.APIKEY))){
                if(apiKey == null){
                    throw new IllegalArgumentException("Need apikey to access.");
                }

                if(apiKey.equalsIgnoreCase(checkApiKey)){
                    //Getting Request_body
                    String postDataResponse = endPointRepository.getRequestBody(route).get("request_body").toString();
                    ObjectMapper obj = new ObjectMapper();
                    obj.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode = obj.readTree(postDataResponse);
                    Object returnData = extractFields(jsonNode);

                    //Sending Data
                    try{
                        ObjectMapper objectMapper = new ObjectMapper();
                        Object object = objectMapper.readValue(requestData, Object.class);
                        jsonString = objectMapper.writeValueAsString(object);
                    } catch (JsonProcessingException e) {
                        jsonString = "\"" + requestData.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
                    }
                    String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
                    ObjectMapper objectMapper = new ObjectMapper();
                    Object object = objectMapper.readValue(sanitizedData, Object.class);

                    String myJson = objectMapper.writeValueAsString(object);
                    endPointRepository.postData(endpoint,myJson);

                    //Getting ResponseBody
                    String responseBody = endPointRepository.getDataEndPoint(route).get("response_body").toString();
                    ObjectMapper objResponse = new ObjectMapper();
                    objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode1 = objResponse.readTree(responseBody);
                    Object returnResponse = extractFields(jsonNode1);

                    assert returnData != null;

                    JsonNode returnDataNode = obj.valueToTree(returnData);
                    JsonNode returnResponseNode = objResponse.valueToTree(returnResponse);

                    boolean hasCommonKey = false;
                    Iterator<String> fieldNames = returnDataNode.fieldNames();
                    while (fieldNames.hasNext()) {
                        String key = fieldNames.next();
                        if (returnResponseNode.has(key)) {
                            hasCommonKey = true;
                            break;
                        }
                    }
                    if(hasCommonKey){
                        return ResponseEntity.ok("Data updated successfully.");
                    }
                    return ResponseEntity.badRequest().body("Bad Request: The data is different from the requirement.");
                }
                throw new IllegalArgumentException("ApiKey isn't Correct");
            }
            throw new IllegalArgumentException("Only access with Token.");
        }
        throw new IllegalArgumentException("This routes is not Method `PUT` ");
    }

    @Override
    public Object accessDeleteRequestURL(String route, String apiKey) throws JsonProcessingException {
        String[] components = route.split("/");
        String username = components[0];
        String projectName = components[1];
        boolean isPublic = endPointRepository.isPublic(projectName,username);
        String checkApiKey = endPointRepository.getApikey(projectName,username);
        String checkAuthentication = endPointRepository.getAuthenticationMethods(projectName,username);
        String authenticationMethod = endPointRepository.getAuthenticationMethod(route);

        if(authenticationMethod.equalsIgnoreCase(String.valueOf(HttpMethod.DELETE))) {
            if (isPublic) {
                String data = endPointRepository.getData(route).toString();
                ObjectMapper objectMapper = new ObjectMapper();
                objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                JsonNode jsonNode = objectMapper.readTree(data);
                return extractFields(jsonNode);
            }
            if (checkAuthentication.equalsIgnoreCase(String.valueOf(AuthenticationMethod.APIKEY))) {
                if (apiKey == null) {
                    throw new IllegalArgumentException("Need apikey to access.");
                }
                if (apiKey.equalsIgnoreCase(checkApiKey)) {
                    String data = endPointRepository.getData(route).toString();
                    ObjectMapper objectMapper = new ObjectMapper();
                    objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
                    JsonNode jsonNode = objectMapper.readTree(data);
                    return extractFields(jsonNode);
                }
                throw new IllegalArgumentException("ApiKey isn't Correct");
            }
            throw new IllegalArgumentException("Only access with Token.");
        }
        throw new IllegalArgumentException("This routes is not Method `DELETE` ");
    }

    @Override
    public UUID getCurrentId(String usernameOfCurrentUser) {
        return endPointRepository.getCurrentId(usernameOfCurrentUser);
    }

    @Override
    public String deleteEndpointByOwner(UUID endpointId) {

        UUID isExist = endPointRepository.getEndPoint(endpointId);
        if(String.valueOf(isExist).equalsIgnoreCase(String.valueOf(endpointId))){
            UUID controllerId = endPointRepository.getControllerID(endpointId);
            UUID projectId = endPointRepository.getProjectIdByControllerId(controllerId);
            String userRoles = endPointRepository.getUserRolesInGroup(currentId(),projectId);
            String subRoles = endPointRepository.getSubRoles(currentId(),projectId);

            if(userRoles == null){
                throw new IllegalArgumentException("Illegal to delete this endpoint.");
            }

            if (userRoles.equalsIgnoreCase(String.valueOf(Role.OWNER))) {
                endPointRepository.deleteEndPoint(endpointId);
                return "Delete Successfully";
            } else{
                if (subRoles.equalsIgnoreCase(String.valueOf(SubRole.EDITOR))) {
                    endPointRepository.deleteEndPoint(endpointId);
                    return "Delete Successfully";
                } else {
                    throw new IllegalArgumentException("You can only view...");
                }
            }
        }
        throw new NotFoundExceptionClass("This endpoint is not exist");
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
    UUID currentId()  {
        return endPointRepository.getCurrentId(getUsernameOfCurrentUser());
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
