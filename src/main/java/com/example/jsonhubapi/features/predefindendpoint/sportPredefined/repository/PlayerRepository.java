package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.repository;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface PlayerRepository {
    @Select("""
            select jsonb_array_elements(predefined_data)
            from predefined_endpoint
            where predefined_name = 'Sport';
            """)

    List<Object> getAllPlayers();


    @Select("""
            SELECT jsonb_build_object('id', obj ->> 'id',
                                      'born', (obj::jsonb -> 'born'),
                                      'name', (obj ->> 'name'),
                                      'team', (obj ->> 'team'),
                                      'shirt', (obj ->> 'shirt'),
                                      'height', (obj ->> 'height'),
                'position', (obj ->> 'position'),
                                      'username', (obj ->> 'username')
                       
                                      ) AS predefined_data
            FROM predefined_endpoint,
                 jsonb_array_elements(predefined_data) AS obj
            WHERE obj ->> 'id' = #{id}::text and predefined_name = 'Sport'
            LIMIT 1;
            """)
//    @Result(column = "players", property = "data")
    @Result(column = "predefined_data", property = "data")
    Object getPlayerById(@Param("id") Integer id);


    @Select("""
            insert into player(players)
            values(CAST(#{data} AS JSON))
            returning players
            """)
    JsonModel insertPlayer(JsonModel jsonModel);
}
