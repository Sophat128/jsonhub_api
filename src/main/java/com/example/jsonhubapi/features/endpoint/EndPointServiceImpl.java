package com.example.jsonhubapi.features.endpoint;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

@Service
public class EndPointServiceImpl implements EndPointService {

    private final EndPointRepository endPointRepository;


    public EndPointServiceImpl(EndPointRepository endPointRepository) {
        this.endPointRepository = endPointRepository;
    }

    @Override
    public void insertData(UUID endpointName, String data,String mockIdentify, UUID currentId, Integer controllerId) throws JsonProcessingException {
        String jsonString;

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Object object = objectMapper.readValue(data, Object.class);
            jsonString = objectMapper.writeValueAsString(object);
        } catch (JsonProcessingException e) {
//            jsonString = "\"" + requestBody.replace("\"", "\\\"") + "\"";
            jsonString = "\"" + data.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
        }

        String sanitizedData = jsonString.replaceAll("[\u0000-\u001f]", "");
        ObjectMapper objectMapper = new ObjectMapper();
        Object object = objectMapper.readValue(sanitizedData, Object.class);

        String myJson = objectMapper.writeValueAsString(object);
        endPointRepository.insertData(endpointName, myJson, mockIdentify, currentId, controllerId, LocalDateTime.now(), LocalDateTime.now());
    }
    @Override
    public Object getDataEndPoint(UUID endpoint) throws JsonProcessingException {
        String endpointDataString = endPointRepository.getDataEndPoint(endpoint).get("end_point_data").toString();
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode = objectMapper.readTree(endpointDataString);
        return extractFields(jsonNode);

    }

    @Override
    public void UpdateThis(String customize1) {
        endPointRepository.Update(customize1);
    }

    @Override
    public String UpdateEndPoint(UUID endpoint, String newData) throws JsonProcessingException {
        LocalDateTime updatedDate = LocalDateTime.now();
        String jsonString;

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

        endPointRepository.updateEndpoint(endpoint,myJson,updatedDate);
        return "Update Successfully";
    }


    @Override
    public UUID getCurrentId(String usernameOfCurrentUser) {
        return endPointRepository.getCurrentId(usernameOfCurrentUser);
    }

    @Override
    public UUID getUserIdByEmail(String email) {
        return endPointRepository.getUserIdByEmail(email);
    }

    @Override
    public String getControllerName(Integer controllerId) {
        return endPointRepository.getControllerName(controllerId);
    }

    @Override
    public void insertUrl(UUID endpointName, String currentUsername, String controllerName,String version, String jsonData){
        endPointRepository.insertUrl(endpointName, currentUsername, controllerName, version ,jsonData);
    }

    @Override
    public void editURL(UUID endpointData,String username, String controllerName) {
        endPointRepository.editURL(endpointData,username,controllerName);
    }

    @Override
    public UUID getEndpointCustom(String customize){
        return endPointRepository.getDataCustom(customize);
    }


    @Override
    public String deleteEndpointByOwner(UUID currentId, String controllerName, UUID currentEndpoint) {


        Integer controllerId = endPointRepository.getControllerId(controllerName);
        Integer projectId = endPointRepository.getProjectIdByControllerName(controllerId);

//        UUID OwnerProjectId = endPointRepository.getOwnerId(projectId);

        Integer findControllerId = endPointRepository.getControllerIdByControllerName(controllerName);
        List<UUID> endpoint = endPointRepository.getEndPointByController(findControllerId);
        List<String> AllController = endPointRepository.getAllController();
        System.out.println("ALL " +AllController );

        for (String s : AllController) {
            if (s.equalsIgnoreCase(controllerName)) {
                for (UUID uuid : endpoint) {
                    if (uuid.equals(currentEndpoint)) {
                        String userRoles = endPointRepository.getUserRolesInGroup(currentId, projectId);
                        System.out.println(currentId);
                        System.out.println(projectId);
                        System.out.println(userRoles);
                        String subRoles = endPointRepository.getSubRoles(currentId, projectId);
                        if (userRoles.equalsIgnoreCase("OWNER")) {
                            endPointRepository.deleteEndPoint(currentEndpoint);
                            return "Delete Successfully";
                        } else {
                            if (subRoles.equalsIgnoreCase("EDITOR")) {
                                endPointRepository.deleteEndPoint(currentEndpoint);
                                return "Delete Successfully";

                            } else {
                                return "You Can Only View...";

                            }
                        }
                    }
                }
                return "Endpoint Does not Exists";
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

}
