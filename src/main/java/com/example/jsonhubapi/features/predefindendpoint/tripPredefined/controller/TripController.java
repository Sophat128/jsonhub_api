package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.controller;


import com.example.jsonhubapi.features.predefindendpoint.model.response.JsonModelResponse;
import com.example.jsonhubapi.features.predefindendpoint.tripPredefined.service.TripService;
import com.example.jsonhubapi.model.response.ResponseMessages;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1/predefine")

@RequiredArgsConstructor
public class TripController {
    public final TripService tripService;
    @GetMapping("/trip")
    @Operation(summary = "predefine trip")
    public ResponseEntity<?> getAllObject() {
        JsonModelResponse jsonModel = new JsonModelResponse();
        List<Object> objects = tripService.getAllTrip();
        List<Map<String, Object>> responseList = new ArrayList<>();
        for (Object obj : objects) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode data = mapper.readTree(obj.toString());
                Map<String, Object> responseMap = new LinkedHashMap<>();
                Map<String, Object> dataMap = extractFields(data);

                responseMap.putAll(dataMap);
                responseList.add(responseMap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        jsonModel.setData(responseList);
        return ResponseEntity.ok().body(jsonModel);
    }

    @GetMapping("/trip/{id}")
    @Operation(summary = "predefine trip by id")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        JsonModelResponse jsonModelResponse = new JsonModelResponse();
        Object jsonModel = tripService.getTripById(id);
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
        jsonModelResponse.setData(dataObject);
        return ResponseEntity.ok(jsonModelResponse);
    }

    // Predefine Post Method
    @PostMapping("/trip")
    @Operation(summary = "post trip")
    public ResponseEntity<?> tripsPOSTMethod (@RequestBody String requestBody) throws JsonProcessingException {
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = tripService.postTripPredefine(requestBody);
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete Method
    @DeleteMapping("/trip")
    @Operation(summary = "delete all trip")
    public ResponseEntity<?> productDeleteMethod (){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = tripService.deleteTripPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete by id Method
    @DeleteMapping("/trip/{id}")
    @Operation(summary = "delete trip by id ")
    public ResponseEntity<?> tripDeleteMethodById (@PathVariable Integer id){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = tripService.deleteTripPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update Method
    @PutMapping("/trip")
    @Operation(summary = "update all trip")
    public ResponseEntity<?> tripUpdateMethod (){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = tripService.updateTripPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update by id Method
    @PutMapping("/trip/{id}")
    @Operation(summary = "update trip by id")
    public ResponseEntity<?> tripUpdateMethodById (@PathVariable Integer id){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = tripService.updateTripPredefine();
        responseMassagesString.setPayload(response);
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
