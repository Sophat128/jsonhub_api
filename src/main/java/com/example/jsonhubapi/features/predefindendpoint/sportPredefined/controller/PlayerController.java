package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.controller;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.model.response.JsonModelResponse;
import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.service.PlayerService;
import com.example.jsonhubapi.model.response.ResponseMessages;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/predefine")
@RequiredArgsConstructor
public class PlayerController {

    public final PlayerService playerService;
    ResponseMessages<String> responseMassagesString = new ResponseMessages<>();


    @GetMapping("/get-all-players")
    @Operation(summary = "getting all predefine players")
    public ResponseEntity<?> getAllObject() {
        JsonModelResponse jsonModelResponse = new JsonModelResponse();
        List<Object> objects = playerService.getAllPlayers();
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (Object obj : objects) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode jsonNode = objectMapper.readTree(obj.toString());
                Map<String, Object> responseMap = new LinkedHashMap<>();
                Map<String, Object> dataMap = extractFields(jsonNode);

                responseMap.putAll(dataMap);
                responseList.add(responseMap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        jsonModelResponse.setData(responseList);
        return ResponseEntity.ok().body(jsonModelResponse);
    }


    @GetMapping("/get-player-by-id/{id}")
    @Operation(summary = "get players by id")
    public ResponseEntity<?> getById(@PathVariable Integer id) throws JsonProcessingException {
        JsonModelResponse jsonModelResponse = new JsonModelResponse();
        Object jsonModel = playerService.getPlayerById(id);
        Object dataObject = null;
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(jsonModel.toString());
                Map<String, Object> responseMap = new LinkedHashMap<>();
                Map<String, Object> dataMap = extractFields(jsonNode);
                responseMap.putAll(dataMap);
                dataObject = dataMap;
            } catch (Exception e) {
                e.printStackTrace();
            }
//
        jsonModelResponse.setData(dataObject);
        return ResponseEntity.ok(jsonModelResponse);
    }

    // Predefine Post Method
    @PostMapping("/insert/player")
    @Operation(summary = "insert player")
    public ResponseEntity<?> productsPOSTMethod (@RequestBody String requestBody) throws JsonProcessingException {
        ResponseMessages<Object> responseMassagesString = new ResponseMessages<>();
        responseMassagesString.setPayload(playerService.postPlayerPredefine(requestBody));
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete Method
    @DeleteMapping("/delete-all-player")
    @Operation(summary = "delete all predefine player")
    public ResponseEntity<?> productDeleteMethod (){
        String response = playerService.deletePlayerPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete by id Method
    @DeleteMapping("/delete-player-by-id/{id}")
    @Operation(summary = "delete player by id")
        public ResponseEntity<?> productDeleteMethodById (@PathVariable Integer id){
        String response = playerService.deletePlayerPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update Method
    @PutMapping("/update-all-player")
    @Operation(summary = "update all predefine player")
    public ResponseEntity<?> productUpdateMethod (@RequestBody(required = false) String newData){
        String response = playerService.updatePlayerPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update by id Method
    @PutMapping("/update-player-id/{id}")
    @Operation(summary = "update player by id")
    public ResponseEntity<?> productUpdateMethodById (@PathVariable Integer id,
                                                      @RequestBody(required = false) String newData) throws JsonProcessingException {
        ResponseMessages<Object> responseMassagesString = new ResponseMessages<>();
        responseMassagesString.setPayload(playerService.updatePlayerPredefineById(newData));
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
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
