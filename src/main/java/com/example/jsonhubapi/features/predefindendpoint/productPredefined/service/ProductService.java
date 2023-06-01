package com.example.jsonhubapi.features.predefindendpoint.productPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;

import java.util.List;

public interface ProductService {
    List<Object> getAllProducts();

    JsonModel getProductById(Long id);

}
