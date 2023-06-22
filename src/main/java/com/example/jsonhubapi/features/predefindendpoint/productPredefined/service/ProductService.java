package com.example.jsonhubapi.features.predefindendpoint.productPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface ProductService {
    List<Object> getAllProducts();

    JsonModel getProductById(Long id);

    Object postProductPredefine(String requestBody) throws JsonProcessingException;

    String deleteProductPredefine();

    String updateProductPredefine();

    Object updateProductPredefineById(String newData) throws JsonProcessingException;
}
