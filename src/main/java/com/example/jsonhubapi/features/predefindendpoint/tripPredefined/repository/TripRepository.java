package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.repository;


import com.example.jsonhubapi.features.predefindendpoint.tripPredefined.model.JsonModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TripRepository {
    @Select("""
            select * from trip
            """)
    @Results(
            id = "jsonMapping", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "place", property = "data"),
    })
    List<JsonModel> getAllTrip();
}
