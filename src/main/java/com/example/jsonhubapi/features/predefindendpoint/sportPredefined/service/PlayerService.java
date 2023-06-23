package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface PlayerService {
    List<Object> getAllPlayers();
    JsonModel insertPlayer(JsonModel jsonModel) throws JsonProcessingException;

    Object getPlayerById(Integer id) throws JsonProcessingException;

    String updatePlayerPredefine();

    String deletePlayerPredefine();

    Object postPlayerPredefine(String requestBody) throws JsonProcessingException;

    Object updatePlayerPredefineById(String newData) throws JsonProcessingException;
}
