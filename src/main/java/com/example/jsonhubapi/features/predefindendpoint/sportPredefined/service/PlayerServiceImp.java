package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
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
    public  List<Object> getAllPlayers(){
        return playerRepository.getAllPlayers();
    }

    @Override
    public Object getPlayerById(Integer id) {
        return playerRepository.getPlayerById(id);
    }

    @Override
    public String updatePlayerPredefine() {
        return "Data changed successfully.";
    }

    @Override
    public String deletePlayerPredefine() {
        return "Data wiped successfully.";
    }

    @Override
    public String postPlayerPredefine(String requestBody) {
        return "Data sent and received.";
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
