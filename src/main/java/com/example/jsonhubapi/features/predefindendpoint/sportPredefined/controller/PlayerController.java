package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.controller;

import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.model.response.JsonModelResponse;
import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.service.PlayerService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1/predefine")
@RequiredArgsConstructor
public class PlayerController {

    public final PlayerService playerService;


    @GetMapping("/players")
//    @Operation(summary = "getting Get Json Object")
    public ResponseEntity<?> getAllObject() {
        JsonModelResponse jsonModelResponse = new JsonModelResponse();
        List<JsonModel> objects = playerService.getAllPlayers();
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (JsonModel obj : objects) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(obj.getData().toString());
                Map<String, Object> responseMap = new LinkedHashMap<>();
//              responseMap.put("id", obj.getId());
                Map<String, Object> dataMap = extractFields(jsonNode);

                responseMap.putAll(dataMap);
//              responseMap.remove("id");
                responseList.add(responseMap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        jsonModelResponse.setData(responseList);
        return ResponseEntity.ok().body(jsonModelResponse);
    }


    @GetMapping("/player/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        JsonModelResponse jsonModelResponse = new JsonModelResponse();
        JsonModel jsonModel = playerService.getById(id);
        Object dataObject = null;
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(jsonModel.getData().toString());
                Map<String, Object> responseMap = new LinkedHashMap<>();
                Map<String, Object> dataMap = extractFields(jsonNode);
                responseMap.putAll(dataMap);
                dataObject = dataMap;
            } catch (Exception e) {
                e.printStackTrace();
            }
        jsonModelResponse.setData(dataObject);
        return ResponseEntity.ok(jsonModelResponse);
    }





    @PostMapping("/insert-player")
    public ResponseEntity<?> insertPlayer(@RequestBody JsonModel jsonModel) throws JsonProcessingException {
        playerService.insertPlayer(jsonModel);
        JsonModelResponse jsonModelResponse = new JsonModelResponse();
        jsonModelResponse.setData(jsonModel.getData());
        return ResponseEntity.ok().body(jsonModelResponse);
    }


    private Map<String, Object> extractFields(JsonNode node) {
        Map<String, Object> map = new LinkedHashMap<>();
        ObjectMapper mapper = new ObjectMapper();
        Iterator<String> fieldNames = node.fieldNames();

        while (fieldNames.hasNext()) {
            String fieldName = fieldNames.next();
            JsonNode fieldNode = node.get(fieldName);
            if (fieldNode.isValueNode()) {
                map.put(fieldName, fieldNode.asText());
                if(fieldNode.isInt()){
                    map.put(fieldName, fieldNode.intValue());
                }
            } else if (fieldNode.isObject()) {
                Map<String, Object> nestedMap = extractFields(fieldNode);
                map.put(fieldName, nestedMap);
            } else if (fieldNode.isArray()) {
                List<Map<String, Object>> nestedList = mapper.convertValue(fieldNode, List.class);
                map.put(fieldName, nestedList);
            }
        }
        return map;
    }

}
