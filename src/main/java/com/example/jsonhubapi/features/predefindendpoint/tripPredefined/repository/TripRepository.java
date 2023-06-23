package com.example.jsonhubapi.features.predefindendpoint.tripPredefined.repository;


import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface TripRepository {
    @Select("""
            select jsonb_array_elements(predefined_data)
            from predefined_endpoint
            where predefined_name = 'Trip';
            """)
    List<Object> getAllTrip();


    @Select("""
            SELECT jsonb_build_object('id', obj ->> 'id',
                                      'name', (obj ->> 'name'),
                                      'hotel', (obj::jsonb -> 'hotel'),
                                      'description', (obj ->> 'description')
                       ) AS predefined_data
            FROM predefined_endpoint,
                 jsonb_array_elements(predefined_data) AS obj
            WHERE obj ->> 'id' = #{id}::text and predefined_name = 'Trip'
            LIMIT 1;
            """)
//    @Result(column = "players", property = "data")
    @Result(column = "predefined_data", property = "data")
    Object getTripById(@Param("id") Integer id);
}
