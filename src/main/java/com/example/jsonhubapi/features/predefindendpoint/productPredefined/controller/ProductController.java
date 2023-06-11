package com.example.jsonhubapi.features.predefindendpoint.productPredefined.controller;


import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.model.response.JsonModelResponse;
import com.example.jsonhubapi.model.response.ResponseMessages;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/* So we map json in controller*/

@RestController
@RequestMapping("/api/v1/predefine")
@RequiredArgsConstructor
public class ProductController {
    public final com.example.jsonhubapi.features.predefindendpoint.productPredefined.service.ProductService ProductService;

    // get all
    @GetMapping("/products")
    @Operation(summary = "predefine-products")
    public ResponseEntity<?> getAllObject() {

        JsonModelResponse jsonModel = new JsonModelResponse();
        List<Object> objects = ProductService.getAllProducts();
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

    // get by id
    @GetMapping("/products/{id}")
    @Operation(summary = "predefine-products-by-id")
    public ResponseEntity<?> getGoodById(@PathVariable Long id) {
        JsonModelResponse jsonModel = new JsonModelResponse();
        JsonModel object = ProductService.getProductById(id);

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


    // Predefine Post Method
    @PostMapping("/products")
    @Operation(summary = "post-predefine-products")
    public ResponseEntity<?> productsPOSTMethod (@RequestBody String requestBody) throws JsonProcessingException {
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = ProductService.postProductPredefine(requestBody);
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete Method
    @DeleteMapping("/products")
    @Operation(summary = "delete-all-predefine-products")
    public ResponseEntity<?> productDeleteMethod (){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = ProductService.deleteProductPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine delete by id Method
    @DeleteMapping("/products/{id}")
    @Operation(summary = "delete-by-id-predefine-products")
    public ResponseEntity<?> productDeleteMethodById (@PathVariable Integer id){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = ProductService.deleteProductPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update Method
    @PutMapping("/products")
    @Operation(summary = "update-all-predefine-products")
    public ResponseEntity<?> productUpdateMethod (){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = ProductService.updateProductPredefine();
        responseMassagesString.setPayload(response);
        responseMassagesString.setDate(LocalDateTime.now());
        responseMassagesString.setStatus(true);
        return ResponseEntity.ok().body(responseMassagesString);
    }

    // Predefine Update by id Method
    @PutMapping("/products/{id}")
    @Operation(summary = "update-by-id-predefine-products")
    public ResponseEntity<?> productUpdateMethodById (@PathVariable Integer id){
        ResponseMessages<String> responseMassagesString = new ResponseMessages<>();
        String response = ProductService.updateProductPredefine();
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
