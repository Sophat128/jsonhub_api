package com.example.jsonhubapi.features.predefindendpoint.productPredefined.controller;


import com.example.jsonhubapi.features.predefindendpoint.productPredefined.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.productPredefined.model.response.JsonModelResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/* So we map json in controller*/

@RestController
@RequestMapping("/api/v1/product")
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class ProductController {
    public final com.example.jsonhubapi.features.predefindendpoint.productPredefined.service.ProductService ProductService;

    // get all
    @GetMapping("/goods")
    @Operation(summary = "getting Get Json Object")
    public ResponseEntity<?> getAllObject() {

        JsonModelResponse jsonModel = new JsonModelResponse();

        List<JsonModel> objects = ProductService.getAllGoods();

        List<Map<String, Object>> responseList = new ArrayList<>();

        for (JsonModel obj : objects) {
            try {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode data = mapper.readTree(obj.getData().toString());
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

    // get by id
    @GetMapping("/goods/{id}")
    public ResponseEntity<?> getGoodById(@PathVariable Long id) {
        JsonModelResponse jsonModel = new JsonModelResponse();
        JsonModel object = ProductService.getGoodById(id);

        if (object == null) {
            jsonModel.setError("Object not found.");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(jsonModel);
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode data = mapper.readTree(object.getData().toString());
            Map<String, Object> responseMap = extractFields(data);

            jsonModel.setData(responseMap);
            return ResponseEntity.ok().body(jsonModel);
        } catch (Exception e) {
            e.printStackTrace();
            jsonModel.setError("Internal server error.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(jsonModel);
        }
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
