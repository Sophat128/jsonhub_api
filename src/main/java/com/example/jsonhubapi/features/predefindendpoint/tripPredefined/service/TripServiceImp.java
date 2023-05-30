package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.service;


import com.example.jsonhubapi.features.predefindendpoint.tripPredefined.model.JsonModel;
import com.example.jsonhubapi.features.predefindendpoint.tripPredefined.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TripServiceImp implements TripService {
    public final TripRepository tripRepository;
    @Override
    public List<JsonModel> getAllTrip() {
        return tripRepository.getAllTrip();
    }
}
