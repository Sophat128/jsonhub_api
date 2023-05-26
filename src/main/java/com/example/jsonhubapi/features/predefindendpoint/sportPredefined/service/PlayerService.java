package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.service;

import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.model.JsonModel;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface PlayerService {
    List<JsonModel> getAllPlayers();
    JsonModel getById(Integer id);
    JsonModel insertPlayer(JsonModel jsonModel) throws JsonProcessingException;
}
