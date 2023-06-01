package com.example.jsonhubapi.features.predefindendpoint.productPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.productPredefined.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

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



}
