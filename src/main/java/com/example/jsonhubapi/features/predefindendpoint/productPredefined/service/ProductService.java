package com.example.jsonhubapi.features.predefindendpoint.productPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.productPredefined.model.JsonModel;

import java.util.List;

public interface ProductService {
    List<JsonModel> getAllGoods();

    JsonModel getGoodById(Long id);

}
