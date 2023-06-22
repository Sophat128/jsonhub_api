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
    ResponseMessages<String> responseMassagesString = new ResponseMessages<>();

    @GetMapping("/get-all-trip")
    @Operation(summary = "getting all trip")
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

    @GetMapping("/get-trip-by-id/{id}")
    @Operation(summary = "get trip by id")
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
    @PostMapping("/insert/trip")
    @Operation(summary = "insert trip")
    public ResponseEntity<?> tripsPOSTMethod (@RequestBody String requestBody) throws JsonProcessingException {
        ResponseMessages<Object> responseMassagesString = new ResponseMessages<>();
        responseMassagesString.setPayload(tripService.postTripPredefine(requestBody));
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete Method
    @DeleteMapping("/delete-all-trip")
    @Operation(summary = "delete all predefine trip")
    public ResponseEntity<?> productDeleteMethod (){
        String response = tripService.deleteTripPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete by id Method
    @DeleteMapping("/delete-trip-by-id/{id}")
    @Operation(summary = "delete trip by id ")
    public ResponseEntity<?> tripDeleteMethodById (@PathVariable Integer id){
        String response = tripService.deleteTripPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update Method
    @PutMapping("/update-all-trip")
    @Operation(summary = "update all predefine trip")
    public ResponseEntity<?> tripUpdateMethod (@RequestBody(required = false) String newData){
        String response = tripService.updateTripPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update by id Method
    @PutMapping("/update-trip-by-id/{id}")
    @Operation(summary = "update trip by id")
    public ResponseEntity<?> tripUpdateMethodById (@PathVariable Integer id,
                                                   @RequestBody(required = false) String newData) throws JsonProcessingException {
        ResponseMessages<Object> responseMassagesString = new ResponseMessages<>();
        responseMassagesString.setPayload(tripService.updateTripPredefineById(newData));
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
