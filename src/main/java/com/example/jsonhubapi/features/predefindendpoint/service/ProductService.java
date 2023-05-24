package com.example.jsonhubapi.features.predefindendpoint.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;

import java.util.List;

public interface ProductService {
    List<JsonModel> getAllGoods();

    JsonModel getGoodById(Long id);

}
