package com.example.jsonhubapi.features.predefindendpoint.repository;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
@Mapper
public interface GoodsRepository {

    @Select("""
            select * from product
            """)
    @Results(
            id = "jsonMapping", value = {
            @Result(column = "id", property = "id"),
            @Result(column = "goods", property = "data"),
    })
    List<JsonModel> getAllGoods();

    @Select("SELECT * FROM product  WHERE id = #{id}")
    @ResultMap("jsonMapping")
    JsonModel getGoodById(@Param("id") Long id);


}