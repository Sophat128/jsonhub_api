package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.service;


import java.util.List;

public interface TripService {
    List<Object> getAllTrip();

    Object getTripById(Integer id);
}
