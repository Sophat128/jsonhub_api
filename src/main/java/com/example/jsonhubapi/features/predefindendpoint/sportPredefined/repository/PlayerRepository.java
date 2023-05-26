package com.example.jsonhubapi.features.predefindendpoint.sportPredefined.repository;

import com.example.jsonhubapi.features.predefindendpoint.sportPredefined.model.JsonModel;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface PlayerRepository {
    @Select("""
            select * from player
            """)
    @Results(
            id = "jsonMapping", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "players", property = "data"),
    })
    List<JsonModel> getAllPlayers();


    @Select("""
            select players from playerbyid
            where data_id = #{id}
            """)
    @Result(column = "players", property = "data")
    JsonModel getById(Integer id);


    @Select("""
            insert into player(players)
            values(CAST(#{data} AS JSON))
            returning players
            """)
    @ResultMap("jsonMapping")
    JsonModel insertPlayer(JsonModel jsonModel);
}
