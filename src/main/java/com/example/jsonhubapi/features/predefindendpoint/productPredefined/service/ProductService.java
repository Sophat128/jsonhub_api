package com.example.jsonhubapi.features.predefindendpoint.productPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.productPredefined.model.JsonModel;

import java.util.List;

public interface ProductService {
    List<Object> getAllGoods();

    JsonModel getGoodById(Long id);

}
