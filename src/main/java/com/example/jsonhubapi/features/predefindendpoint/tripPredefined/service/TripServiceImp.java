package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.service;


import com.example.jsonhubapi.features.predefindendpoint.tripPredefined.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TripServiceImp implements TripService {
    public final TripRepository tripRepository;
    @Override
    public List<Object> getAllTrip() {
        return tripRepository.getAllTrip();
    }
    @Override
    public Object getTripById(Integer id) {
        return tripRepository.getTripById(id);
    }

    @Override
    public String updateTripPredefine() {
        return "Data changed successfully.";
    }

    @Override
    public String deleteTripPredefine() {
        return "Data wiped successfully.";
    }

    @Override
    public String postTripPredefine(String requestBody) {
        return "Data sent and received.";
    }
}
