package com.example.jsonhubapi.features.predefindendpoint.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.repository.GoodsRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class ProductServiceImp implements ProductService {
    public final GoodsRepository goodsRepository;

    @Override
    public List<JsonModel> getAllGoods(){
        return goodsRepository.getAllGoods();
    }



    @Override
    public JsonModel getGoodById(Long id) {
        return goodsRepository.getGoodById(id);
    }



}
