package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.service;


import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface TripService {
    List<Object> getAllTrip();

    Object getTripById(Integer id);

    String updateTripPredefine();

    String deleteTripPredefine();

    Object postTripPredefine(String requestBody) throws JsonProcessingException;

    Object updateTripPredefineById(String newData)throws JsonProcessingException;
}
