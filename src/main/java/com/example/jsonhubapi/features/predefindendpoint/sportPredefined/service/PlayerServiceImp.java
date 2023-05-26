package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.repository.PlayerRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@RequiredArgsConstructor
public class PlayerServiceImp implements PlayerService{
    public final PlayerRepository playerRepository;

    @Override
    public  List<JsonModel> getAllPlayers(){
        return playerRepository.getAllPlayers();
    }

    @Override
    public JsonModel getById(Integer id) {
        return playerRepository.getById(id);
    }


    @Override
    public JsonModel insertPlayer(JsonModel jsonModel) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        String toJson = objectMapper.writeValueAsString(jsonModel);
        jsonModel.setData(toJson);
        System.out.println(toJson);
        return playerRepository.insertPlayer(jsonModel);
    }


}
