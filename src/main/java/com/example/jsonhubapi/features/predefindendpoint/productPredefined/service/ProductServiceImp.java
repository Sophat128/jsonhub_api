package com.example.jsonhubapi.features.predefindendpoint.productPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.productPredefined.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class ProductServiceImp implements ProductService {
    public final ProductRepository goodsRepository;

    String jsonString;
    @Override
    public List<Object> getAllProducts(){
        return goodsRepository.getAllProducts();
    }


    @Override
    public JsonModel getProductById(Long id) {
        return goodsRepository.getProductById(id);
    }

    @Override
    public String postProductPredefine(String requestBody) throws JsonProcessingException {
        return "Data sent and received.";
    }

    @Override
    public String deleteProductPredefine() {
        return "Data wiped successfully.";
    }

    @Override
    public String updateProductPredefine() {
        return "Data changed successfully.";
    }


}
