package com.example.jsonhubapi.features.predefindendpoint.productPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.productPredefined.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;


@Service
@RequiredArgsConstructor
public class ProductServiceImp implements ProductService {
    public final ProductRepository goodsRepository;
    @Override
    public List<Object> getAllProducts(){
        return goodsRepository.getAllProducts();
    }


    @Override
    public JsonModel getProductById(Long id) {
        return goodsRepository.getProductById(id);
    }

    @Override
    public Object postProductPredefine(String requestBody) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode = objectMapper.readTree(requestBody);
        return extractFields(jsonNode);
    }
    @Override
    public String deleteProductPredefine() {
        return "Data wiped successfully.";
    }

    @Override
    public String updateProductPredefine() {
        return "Data changed successfully.";
    }

    @Override
    public Object updateProductPredefineById(String newData) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, false);
        JsonNode jsonNode = objectMapper.readTree(newData);
        return extractFields(jsonNode);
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
