package com.example.jsonhubapi.features.endpoint;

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
//    public String insertData(EndpointController.HttpMethod httpMethod, String data, String mockIdentify, UUID currentId, UUID controllerId, String path) throws JsonProcessingException {
//
//        String baseRoute = endPointRepository.getBaseRoute(controllerId);
//
//        UUID endpointName = UUID.randomUUID();
//        if(httpMethod.name().equalsIgnoreCase("GET")){
//            try {
//                ObjectMapper objectMapper = new ObjectMapper();
//                Object object = objectMapper.readValue(data, Object.class);
//                jsonString = objectMapper.writeValueAsString(object);
//            } catch (JsonProcessingException e) {
//                jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
//            }
//            String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
//            ObjectMapper objectMapper = new ObjectMapper();
//            Object object = objectMapper.readValue(sanitizedData, Object.class);
//
//            String myJson = objectMapper.writeValueAsString(object);
//
//            List<String> checkPath = endPointRepository.getPath(controllerId);
//
////            TODO
//            UUID endpointUrl = endPointRepository.getEndpointURL(path);
//            String method = endPointRepository.getAuthenticationMethod(endpointUrl);
//            System.out.println(method);
//
//            for (String s : checkPath) {
//                if (s.equalsIgnoreCase(path) && method.equalsIgnoreCase("GET")) {
//                    throw new IllegalArgumentException("This route is already exists.");
//                }
//            }
//            endPointRepository.methodGET(httpMethod.name(),endpointName,myJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
//            return  "http://localhost:8080/"+baseRoute +"/"+ path;
//        }else if(httpMethod.name().equalsIgnoreCase("POST")){
//            try {
//                ObjectMapper objectMapper = new ObjectMapper();
//                Object object = objectMapper.readValue(data, Object.class);
//                jsonString = objectMapper.writeValueAsString(object);
//            } catch (JsonProcessingException e) {
//                jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
//            }
//            String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
//            ObjectMapper objectMapper = new ObjectMapper();
//            Object object = objectMapper.readValue(sanitizedData, Object.class);
//            String myJson = objectMapper.writeValueAsString(object);
//
////            TODO
//
//            UUID endpointUrl = endPointRepository.getEndpointURL(path);
//            String method = endPointRepository.getAuthenticationMethod(endpointUrl);
//            System.out.println(method);
//
//            List<String> checkPath = endPointRepository.getPath(controllerId);
//            for (String s : checkPath){
//                if (s.equalsIgnoreCase(path) && method.equalsIgnoreCase("POST")) {
//                    throw new IllegalArgumentException("This route is already exists.");
//                }
//            }
//            endPointRepository.methodPOST(httpMethod.name(),endpointName, myJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
//            return  "http://localhost:8080/"+baseRoute +"/"+ path;
//        }else if(httpMethod.name().equalsIgnoreCase("DELETE")){
//            try {
//                ObjectMapper objectMapper = new ObjectMapper();
//                Object object = objectMapper.readValue(data, Object.class);
//                jsonString = objectMapper.writeValueAsString(object);
//            } catch (JsonProcessingException e) {
//                jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
//            }
//            String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
//            ObjectMapper objectMapper = new ObjectMapper();
//            Object object = objectMapper.readValue(sanitizedData, Object.class);
//            String myJson = objectMapper.writeValueAsString(object);
//
//            String responseBody = "Data delete Successfully.";
//            try {
//                ObjectMapper obj = new ObjectMapper();
//                Object myobj = obj.readValue(responseBody, Object.class);
//                jsonString = obj.writeValueAsString(myobj);
//            } catch (JsonProcessingException e) {
//                jsonString = "\"" + responseBody.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
//            }
//            String objData = jsonString.replaceAll("[\u0000-\u001f]", "");
//            ObjectMapper mapper = new ObjectMapper();
//            Object obj1 = mapper.readValue(objData, Object.class);
//            String toJson = mapper.writeValueAsString(obj1);
//
//            List<String> checkPath = endPointRepository.getPath(controllerId);
//            for (String s : checkPath){
//                if (s.equalsIgnoreCase(path)) {
//                    throw new IllegalArgumentException("This route is already exists.");
//                }
//            }
//            endPointRepository.methodDELETE(httpMethod.name(),endpointName,myJson,toJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
//            return  "http://localhost:8080/"+baseRoute +"/"+ path;
//        }else if(httpMethod.name().equalsIgnoreCase("PUT")){
//            try {
//                ObjectMapper objectMapper = new ObjectMapper();
//                Object object = objectMapper.readValue(data, Object.class);
//                jsonString = objectMapper.writeValueAsString(object);
//            } catch (JsonProcessingException e) {
//                jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
//            }
//            String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
//            ObjectMapper objectMapper = new ObjectMapper();
//            Object object = objectMapper.readValue(sanitizedData, Object.class);
//            String myJson = objectMapper.writeValueAsString(object);
//            List<String> checkPath = endPointRepository.getPath(controllerId);
//            for (String s : checkPath){
//                if (s.equalsIgnoreCase(path)) {
//                    throw new IllegalArgumentException("This route is already exists.");
//                }
//            }
//            endPointRepository.methodUPDATE(httpMethod.name(),endpointName,myJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
//            return  "http://localhost:8080/"+baseRoute +"/"+ path;
//        }else{
//            throw new IllegalArgumentException("AuthenticationMethod isn't in the scope.");
//        }
//    }
    public String insertData(EndpointController.HttpMethod httpMethod, String data, String mockIdentify, UUID currentId, UUID controllerId, String path) throws JsonProcessingException {

        String baseRoute = endPointRepository.getBaseRoute(controllerId);
        UUID endpointName = UUID.randomUUID();
        ObjectMapper objectMapper = new ObjectMapper();

        String jsonString;
        Object object;
        try {
            object = objectMapper.readValue(data, Object.class);
            jsonString = objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        }
        String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");

        switch (httpMethod) {
            case GET -> {
                checkEndpointPathExists(path, controllerId);
//            endPointRepository.methodGET(httpMethod.name(),endpointName,myJson,mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);

                endPointRepository.methodGET(httpMethod.name(), endpointName, sanitizedData, mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
            }
            case POST -> {
                checkEndpointPathExists(path, controllerId);
                endPointRepository.methodPOST(httpMethod.name(), endpointName, sanitizedData, mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
            }
            case DELETE -> endpointDelete(sanitizedData, controllerId, path);
            case PUT -> {
                checkEndpointPathExists(path, controllerId);
                endPointRepository.methodUPDATE(httpMethod.name(), endpointName, sanitizedData, mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
            }
            default -> throw new IllegalArgumentException("Invalid HTTP method");
        }

        return "http://localhost:8080/" + baseRoute + "/" + path;
    }

    private void checkEndpointPathExists(String path, UUID controllerId) {
        List<String> endpointPaths = endPointRepository.getPath(controllerId);
        if (endpointPaths.contains(path)) {
            throw new IllegalArgumentException("This route already exists");
        }
    }

    private void endpointDelete(String sanitizedData, UUID controllerId, String path) throws JsonProcessingException {
        checkEndpointPathExists(path, controllerId);
        endPointRepository.methodDELETE(EndpointController.HttpMethod.DELETE.name(), UUID.randomUUID(), sanitizedData, "Data delete Successfully.", null, null, controllerId, LocalDateTime.now(), LocalDateTime.now(), path);
    }

    @Override
    public Object getDataEndPoint(UUID endpoint) throws JsonProcessingException {
        String endpointDataString = endPointRepository.getDataEndPoint(endpoint).get("response_body").toString();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode = objectMapper.readTree(endpointDataString);
        return extractFields(jsonNode);
    }

    @Override
    public String UpdateEndPoint(UUID endpoint, String newData) throws JsonProcessingException {
        LocalDateTime updatedDate = LocalDateTime.now();
        try {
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

        endPointRepository.updateEndpoint(endpoint, myJson, updatedDate);
        return "Update Successfully";
    }


    @Override
    public ResponseEntity<Object> getData(String route) throws JsonProcessingException {
        String data = endPointRepository.getData(route).toString();

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode = objectMapper.readTree(data);
        Object response = extractFields(jsonNode);
        return ResponseEntity.ok(response);
    }

    @Override
    public void editURL(String path, String newPath) {
        endPointRepository.editURL(path, newPath);
    }

    @Override
    public ResponseEntity<String> postData(UUID endpoint, String data) throws JsonProcessingException {
        String authenticationMethod = endPointRepository.getAuthenticationMethod(endpoint);
        if (authenticationMethod.equalsIgnoreCase("POST")) {
            //Getting Request_body
            String postDataResponse = endPointRepository.getRequestBody(endpoint).get("request_body").toString();
            ObjectMapper obj = new ObjectMapper();
            obj.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
            JsonNode jsonNode = obj.readTree(postDataResponse);
            Object returnData = extractFields(jsonNode);

            //Sending Data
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
            endPointRepository.postData(endpoint, myJson);

            //Getting ResponseBody
            String responseBody = endPointRepository.getDataEndPoint(endpoint).get("response_body").toString();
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

            if (hasCommonKey) {
                return ResponseEntity.ok("Data posted successfully.");
            }
            return ResponseEntity.badRequest().body("Bad Request: The data is different from the requirement.");
        }
        throw new IllegalArgumentException("This routes is not Method `POST` ");
    }

    @Override
    public Object deleteMethod(UUID route) throws JsonProcessingException {
        String authenticationMethod = endPointRepository.getAuthenticationMethod(route);
        String endpointDataString = endPointRepository.getDataEndPoint(route).get("response_body").toString();
        if (authenticationMethod.equalsIgnoreCase("DELETE")) {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
            JsonNode jsonNode = objectMapper.readTree(endpointDataString);
            Object response = extractFields(jsonNode);
            return response;
        }
        throw new IllegalArgumentException("Authentication Method isn't in the Scope");
    }

    @Override
    public ResponseEntity<String> updateMethod(UUID route, String data) throws JsonProcessingException {
        //Getting Request_body
        String postDataResponse = endPointRepository.getRequestBody(route).get("request_body").toString();
        ObjectMapper obj = new ObjectMapper();
        obj.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode = obj.readTree(postDataResponse);
        Object returnData = extractFields(jsonNode);

        //Sending Data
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
        endPointRepository.postData(route, myJson);

        //Getting ResponseBody
        String responseBody = endPointRepository.getDataEndPoint(route).get("response_body").toString();
        ObjectMapper objResponse = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode1 = objResponse.readTree(responseBody);
        Object returnResponse = extractFields(jsonNode1);

        assert returnData != null;
        if (returnData.equals(returnResponse)) {
            return ResponseEntity.ok("Data updated successfully.");
        }
        return ResponseEntity.badRequest().body("The data is different from the requirement.");
    }

    @Override
    public UUID getEndpointURL(String route) {
        return endPointRepository.getEndpointURL(route);
    }

    @Override
    public UUID getCurrentId(String usernameOfCurrentUser) {
        return endPointRepository.getCurrentId(usernameOfCurrentUser);
    }

    @Override
    public String deleteEndpointByOwner(String controllerName, UUID currentEndpoint) {

        UUID controllerId = endPointRepository.getControllerId(controllerName);
        UUID projectId = endPointRepository.getProjectIdByControllerId(controllerId);
        Integer findControllerId = endPointRepository.getControllerIdByControllerName(controllerName);
        List<UUID> endpoint = endPointRepository.getEndPointByController(findControllerId);
        List<String> AllController = endPointRepository.getAllController();

        for (String s : AllController) {
            if (s.equalsIgnoreCase(controllerName)) {
                for (UUID uuid : endpoint) {
                    if (uuid.equals(currentEndpoint)) {
                        String userRoles = endPointRepository.getUserRolesInGroup(currentId(), projectId);
                        String subRoles = endPointRepository.getSubRoles(currentId(), projectId);
                        if (userRoles.equalsIgnoreCase("OWNER")) {
                            endPointRepository.deleteEndPoint(currentEndpoint);
                            return "Delete Successfully";
                        } else {
                            if (subRoles.equalsIgnoreCase("EDITOR")) {
                                endPointRepository.deleteEndPoint(currentEndpoint);
                                return "Delete Successfully";

                            } else {
                                throw new IllegalArgumentException("You Can Only View...");
                            }
                        }
                    }
                }
                throw new NotFoundExceptionClass("Endpoint Does not Exists");
            }
        }
        return "";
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

    UUID currentId() {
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
